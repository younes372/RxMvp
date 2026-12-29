package younes.yones.activity.playground.mvp;

import java.util.List;
import java.util.concurrent.TimeUnit;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import younes.yones.datamodel.Operator;

/**
 * Orchestrates the Rx Playground: turns UI events into streams, runs the selected
 * operator pipeline off the main thread and hands the emitted items back to the view.
 */
public class PlaygroundPersenter {

	private final PlaygroundView view;
	private final PlaygroundModle modle;

	private final CompositeDisposable disposable = new CompositeDisposable( );

	public PlaygroundPersenter( PlaygroundView view, PlaygroundModle modle ) {
		this.view = view;
		this.modle = modle;
	}

	public void onCreate( ) {
		view.setOperators( Operator.values( ) );

		// explicit "Run pipeline" clicks
		disposable.add( view.runClicks( ).subscribe( new Consumer< Object >( ) {
			@Override
			public void accept( Object ignored ) {
				run( );
			}
		} ) );

		// picking another operator re-runs the pipeline immediately
		// (itemSelections is an InitialValueObservable, skip(1) ignores the initial position)
		disposable.add( view.operatorSelections( ).skip( 1 ).subscribe( new Consumer< Integer >( ) {
			@Override
			public void accept( Integer position ) {
				run( );
			}
		} ) );

		// live mode: wait until the user stops typing for DEBOUNCE_MS, then re-run
		// (textChanges is an InitialValueObservable, skip(1) ignores the prefilled text)
		disposable.add( view.inputChanges( )
				.skip( 1 )
				.debounce( PlaygroundModle.DEBOUNCE_MS, TimeUnit.MILLISECONDS )
				.observeOn( AndroidSchedulers.mainThread( ) )
				.subscribe( new Consumer< CharSequence >( ) {
					@Override
					public void accept( CharSequence text ) {
						run( );
					}
				} ) );

		run( );
	}

	public void onDestory( ) {
		disposable.dispose( );
	}

	private void run( ) {
		Operator operator = view.getSelectedOperator( );
		List< Integer > input = modle.parseInput( view.getInputText( ) );

		if ( input.isEmpty( ) ) {
			view.showEmptyInput( );
			return;
		}

		view.showPipeline( modle.pipeline( operator, input ) );

		disposable.add( modle.run( operator, input )
				.subscribeOn( Schedulers.io( ) )
				.observeOn( AndroidSchedulers.mainThread( ) )
				.toList( )
				.subscribe( new Consumer< List< String > >( ) {
					@Override
					public void accept( List< String > results ) {
						view.showResults( results );
					}
				}, new Consumer< Throwable >( ) {
					@Override
					public void accept( Throwable throwable ) {
						view.showError( throwable.getMessage( ) );
					}
				} ) );
	}
}
