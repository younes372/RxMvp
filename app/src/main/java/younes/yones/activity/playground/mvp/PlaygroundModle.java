package younes.yones.activity.playground.mvp;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;
import io.reactivex.functions.BiFunction;
import io.reactivex.functions.Function;
import io.reactivex.functions.Predicate;
import younes.yones.datamodel.Operator;

/**
 * Pure-Java Rx pipelines behind the Rx Playground screen.
 * Intentionally free of Android imports so every operator can be unit-tested on the JVM.
 */
public class PlaygroundModle {

	public static final long DEBOUNCE_MS = 400;

	private static final Function< Integer, String > TO_STRING = new Function< Integer, String >( ) {
		@Override
		public String apply( Integer value ) {
			return String.valueOf( value );
		}
	};

	/**
	 * Turns "1, 2;3  4" into [1, 2, 3, 4].
	 * Invalid tokens are ignored instead of crashing the stream.
	 */
	public List< Integer > parseInput( String raw ) {
		List< Integer > numbers = new ArrayList<>( );
		if ( raw == null ) {
			return numbers;
		}

		String[] tokens = raw.split( "[,\\s;]+" );
		for ( String token : tokens ) {
			String trimmed = token.trim( );
			if ( trimmed.isEmpty( ) ) {
				continue;
			}
			try {
				numbers.add( Integer.parseInt( trimmed ) );
			} catch ( NumberFormatException ignored ) {
				// keep the playground alive even when the user types letters
			}
		}
		return numbers;
	}

	public String pipeline( Operator operator, List< Integer > input ) {
		return "fromIterable(" + input + ")." + operator.getChain( );
	}

	public Observable< String > run( Operator operator, List< Integer > input ) {
		Observable< Integer > source = Observable.fromIterable( input );

		switch ( operator ) {
			case MAP:
				return source.map( new Function< Integer, String >( ) {
					@Override
					public String apply( Integer x ) {
						return String.valueOf( x * x );
					}
				} );

			case FILTER:
				return source.filter( new Predicate< Integer >( ) {
					@Override
					public boolean test( Integer x ) {
						return x % 2 == 0;
					}
				} ).map( TO_STRING );

			case SCAN:
				// scan(seed, ...) emits the seed first, so skip(1) exposes only the running sums
				return source.scan( 0, new BiFunction< Integer, Integer, Integer >( ) {
					@Override
					public Integer apply( Integer sum, Integer x ) {
						return sum + x;
					}
				} ).skip( 1 ).map( TO_STRING );

			case BUFFER:
				return source.buffer( 2 ).map( new Function< List< Integer >, String >( ) {
					@Override
					public String apply( List< Integer > batch ) {
						return batch.toString( );
					}
				} );

			case DISTINCT:
				return source.distinctUntilChanged( ).map( TO_STRING );

			case TAKE:
				return source.take( 3 ).map( TO_STRING );

			case SKIP:
				return source.skip( 1 ).map( TO_STRING );

			case ZIP:
				return source.zipWith( Observable.range( 1, input.size( ) ),
						new BiFunction< Integer, Integer, String >( ) {
							@Override
							public String apply( Integer value, Integer index ) {
								return index + " x " + value + " = " + ( index * value );
							}
						} );

			case ERROR:
				return source.map( new Function< Integer, String >( ) {
					@Override
					public String apply( Integer x ) {
						if ( x == 3 ) {
							throw new IllegalStateException( "boom at 3" );
						}
						return String.valueOf( x );
					}
				} ).onErrorReturn( new Function< Throwable, String >( ) {
					@Override
					public String apply( Throwable throwable ) {
						return "fallback(-1) after " + throwable.getMessage( );
					}
				} );

			default:
				throw new IllegalArgumentException( "Unsupported operator: " + operator );
		}
	}
}
