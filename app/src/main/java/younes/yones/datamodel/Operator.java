package younes.yones.datamodel;

/**
 * Operators showcased in the Rx Playground screen.
 * Each entry carries its UI label and its marble-style operator chain.
 */
public enum Operator {
	MAP( "map (x squared)", "map(x -> x * x)" ),
	FILTER( "filter (even)", "filter(x -> x % 2 == 0)" ),
	SCAN( "scan (running sum)", "scan(0, (sum, x) -> sum + x).skip(1)" ),
	BUFFER( "buffer (pairs)", "buffer(2)" ),
	DISTINCT( "distinctUntilChanged", "distinctUntilChanged()" ),
	TAKE( "take (first 3)", "take(3)" ),
	SKIP( "skip (first)", "skip(1)" ),
	ZIP( "zip (with index)", "zipWith(range(1, n), (x, i) -> i * x)" ),
	ERROR( "onErrorReturn", "map(throw at 3).onErrorReturn(fallback)" );

	private final String label;
	private final String chain;

	Operator( String label, String chain ) {
		this.label = label;
		this.chain = chain;
	}

	public String getChain( ) {
		return chain;
	}

	@Override
	public String toString( ) {
		return label;
	}
}
