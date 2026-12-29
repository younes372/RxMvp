package younes.yones.activity.playground.mvp;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import younes.yones.datamodel.Operator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PlaygroundModleTest {

	private PlaygroundModle modle;

	@Before
	public void setUp( ) {
		modle = new PlaygroundModle( );
	}

	@Test
	public void parseInput_acceptsCommasSpacesAndSemicolons( ) {
		assertEquals( Arrays.asList( 1, 2, 3, 4 ), modle.parseInput( "1, 2;3  4" ) );
	}

	@Test
	public void parseInput_ignoresInvalidTokens( ) {
		assertEquals( Arrays.asList( 5, 7 ), modle.parseInput( "5, abc, 7, ," ) );
	}

	@Test
	public void parseInput_handlesNullAndBlank( ) {
		assertTrue( modle.parseInput( null ).isEmpty( ) );
		assertTrue( modle.parseInput( "   " ).isEmpty( ) );
	}

	@Test
	public void map_squaresEachNumber( ) {
		modle.run( Operator.MAP, Arrays.asList( 1, 2, 3 ) )
				.test( )
				.assertResult( "1", "4", "9" );
	}

	@Test
	public void filter_keepsEvenNumbers( ) {
		modle.run( Operator.FILTER, Arrays.asList( 1, 2, 3, 4, 5 ) )
				.test( )
				.assertResult( "2", "4" );
	}

	@Test
	public void scan_emitsRunningSumWithoutSeed( ) {
		modle.run( Operator.SCAN, Arrays.asList( 1, 2, 3 ) )
				.test( )
				.assertResult( "1", "3", "6" );
	}

	@Test
	public void buffer_groupsItemsInPairsIncludingTail( ) {
		modle.run( Operator.BUFFER, Arrays.asList( 1, 2, 3 ) )
				.test( )
				.assertResult( "[1, 2]", "[3]" );
	}

	@Test
	public void distinct_dropsOnlyConsecutiveDuplicates( ) {
		modle.run( Operator.DISTINCT, Arrays.asList( 1, 1, 2, 2, 1, 3 ) )
				.test( )
				.assertResult( "1", "2", "1", "3" );
	}

	@Test
	public void take_emitsAtMostThreeItems( ) {
		modle.run( Operator.TAKE, Arrays.asList( 1, 2, 3, 4, 5 ) )
				.test( )
				.assertResult( "1", "2", "3" );
	}

	@Test
	public void skip_dropsFirstItem( ) {
		modle.run( Operator.SKIP, Arrays.asList( 1, 2, 3 ) )
				.test( )
				.assertResult( "2", "3" );
	}

	@Test
	public void zip_pairsValuesWithOneBasedIndex( ) {
		modle.run( Operator.ZIP, Arrays.asList( 10, 20 ) )
				.test( )
				.assertResult( "1 x 10 = 10", "2 x 20 = 40" );
	}

	@Test
	public void error_recoversUsingFallback( ) {
		modle.run( Operator.ERROR, Arrays.asList( 1, 2, 3, 4 ) )
				.test( )
				.assertResult( "1", "2", "fallback(-1) after boom at 3" );
	}

	@Test
	public void pipeline_describesChainWithInput( ) {
		assertEquals( "fromIterable([1, 2]).map(x -> x * x)",
				modle.pipeline( Operator.MAP, Arrays.asList( 1, 2 ) ) );
	}
}
