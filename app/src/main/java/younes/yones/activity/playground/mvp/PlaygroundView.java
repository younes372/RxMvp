package younes.yones.activity.playground.mvp;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.jakewharton.rxbinding2.view.RxView;
import com.jakewharton.rxbinding2.widget.RxAdapterView;
import com.jakewharton.rxbinding2.widget.RxTextView;
import com.mindorks.butterknifelite.ButterKnifeLite;
import com.mindorks.butterknifelite.annotations.BindView;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;
import younes.yones.R;
import younes.yones.adapter.AdapterPlaygroundResults;
import younes.yones.datamodel.Operator;

/**
 * Passive view of the Rx Playground screen.
 * It exposes Rx streams for user input and renders whatever the presenter pushes back.
 */
public class PlaygroundView extends FrameLayout {

	@BindView( R.id.spinner_operator )
	Spinner operatorSpinner;

	@BindView( R.id.edit_input )
	EditText inputEditText;

	@BindView( R.id.button_run )
	Button runButton;

	@BindView( R.id.text_pipeline )
	TextView pipelineText;

	@BindView( R.id.text_empty )
	TextView emptyText;

	@BindView( R.id.recycler_results )
	RecyclerView resultsRecycler;

	private final AdapterPlaygroundResults resultsAdapter = new AdapterPlaygroundResults( );

	private Operator[] operators = Operator.values( );

	public PlaygroundView( @NonNull Context context ) {
		super( context );
		View view = inflate( context, R.layout.activity_playground, this );
		ButterKnifeLite.bind( this, view );

		resultsRecycler.setLayoutManager( new LinearLayoutManager( context ) );
		resultsRecycler.setAdapter( resultsAdapter );
	}

	public void setOperators( Operator[] values ) {
		this.operators = values;
		List< String > labels = new ArrayList<>( );
		for ( Operator operator : values ) {
			labels.add( operator.toString( ) );
		}
		ArrayAdapter< String > spinnerAdapter = new ArrayAdapter<>( getContext( ),
				android.R.layout.simple_spinner_item, labels );
		spinnerAdapter.setDropDownViewResource( android.R.layout.simple_spinner_dropdown_item );
		operatorSpinner.setAdapter( spinnerAdapter );
	}

	public Observable< Object > runClicks( ) {
		return RxView.clicks( runButton );
	}

	public Observable< Integer > operatorSelections( ) {
		return RxAdapterView.itemSelections( operatorSpinner );
	}

	public Observable< CharSequence > inputChanges( ) {
		return RxTextView.textChanges( inputEditText );
	}

	public String getInputText( ) {
		return inputEditText.getText( ).toString( );
	}

	public Operator getSelectedOperator( ) {
		int position = operatorSpinner.getSelectedItemPosition( );
		if ( position < 0 || position >= operators.length ) {
			return operators[ 0 ];
		}
		return operators[ position ];
	}

	public void showPipeline( String pipeline ) {
		pipelineText.setText( pipeline );
	}

	public void showResults( List< String > results ) {
		emptyText.setVisibility( GONE );
		resultsRecycler.setVisibility( VISIBLE );
		resultsAdapter.setItems( results );
	}

	public void showEmptyInput( ) {
		resultsAdapter.setItems( new ArrayList< String >( ) );
		pipelineText.setText( R.string.playground_hint );
		emptyText.setText( R.string.playground_empty_input );
		emptyText.setVisibility( VISIBLE );
		resultsRecycler.setVisibility( GONE );
	}

	public void showError( String message ) {
		resultsAdapter.setItems( new ArrayList< String >( ) );
		emptyText.setText( "error: " + message );
		emptyText.setVisibility( VISIBLE );
		resultsRecycler.setVisibility( GONE );
	}
}
