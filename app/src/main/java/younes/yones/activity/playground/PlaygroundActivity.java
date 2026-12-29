package younes.yones.activity.playground;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;

import younes.yones.activity.playground.mvp.PlaygroundModle;
import younes.yones.activity.playground.mvp.PlaygroundPersenter;
import younes.yones.activity.playground.mvp.PlaygroundView;

/**
 * A small interactive RxJava2 playground: pick an operator, type numbers and
 * watch the resulting stream live (debounced while typing).
 */
public class PlaygroundActivity extends AppCompatActivity {

	public static void start( Context context ) {
		context.startActivity( new Intent( context, PlaygroundActivity.class ) );
	}

	private PlaygroundPersenter persenter;

	@Override
	protected void onCreate( Bundle savedInstanceState ) {
		super.onCreate( savedInstanceState );

		PlaygroundModle modle = new PlaygroundModle( );
		PlaygroundView view = new PlaygroundView( this );

		setContentView( view );

		persenter = new PlaygroundPersenter( view, modle );
		persenter.onCreate( );
	}

	@Override
	protected void onDestroy( ) {
		super.onDestroy( );
		persenter.onDestory( );
	}
}
