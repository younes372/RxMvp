package younes.yones.adapter;

import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import younes.yones.R;

/**
 * Renders the items emitted by the selected Rx operator pipeline.
 */
public class AdapterPlaygroundResults extends RecyclerView.Adapter< AdapterPlaygroundResults.ResultHolder > {

	private final List< String > items = new ArrayList<>( );

	public void setItems( List< String > newItems ) {
		items.clear( );
		if ( newItems != null ) {
			items.addAll( newItems );
		}
		notifyDataSetChanged( );
	}

	@Override
	public ResultHolder onCreateViewHolder( ViewGroup parent, int viewType ) {
		View view = LayoutInflater.from( parent.getContext( ) )
				.inflate( R.layout.row_playground_result, parent, false );
		return new ResultHolder( view );
	}

	@Override
	public void onBindViewHolder( ResultHolder holder, int position ) {
		holder.indexText.setText( String.valueOf( position + 1 ) );
		holder.valueText.setText( items.get( position ) );
	}

	@Override
	public int getItemCount( ) {
		return items.size( );
	}

	public static class ResultHolder extends RecyclerView.ViewHolder {

		final TextView indexText;
		final TextView valueText;

		public ResultHolder( View itemView ) {
			super( itemView );
			indexText = ( TextView ) itemView.findViewById( R.id.text_result_index );
			valueText = ( TextView ) itemView.findViewById( R.id.text_result_value );
		}
	}
}
