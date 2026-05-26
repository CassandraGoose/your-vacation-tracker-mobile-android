package com.example.vacationtracker.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationtracker.R;
import com.example.vacationtracker.controllers.ExcursionDetails;
import com.example.vacationtracker.entities.Excursion;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {

    private List<Excursion> mExcursions;

    private final LayoutInflater mInflater;
    private String mVacationTitle;
    private long mVacationStart, mVacationEnd;

    public ExcursionAdapter(Context context, String vacationTitle, long vacationStart, long vacationEnd) {
        mInflater = LayoutInflater.from(context);
        this.mVacationTitle = vacationTitle;
        this.mVacationStart = vacationStart;
        this.mVacationEnd = vacationEnd;
    }

    public class ExcursionViewHolder extends RecyclerView.ViewHolder {
        private final TextView excursionItemView;
        private final Context context;

        public ExcursionViewHolder(@NonNull View itemView) {
        super(itemView);
            context = itemView.getContext();
            excursionItemView = itemView.findViewById(R.id.generalItemTextView);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getBindingAdapterPosition();
                    final Excursion currentExcursion = mExcursions.get(position);
                    Intent intent = new Intent(context, ExcursionDetails.class);
                    intent.putExtra("id", currentExcursion.getExcursionID());
                    intent.putExtra("vacationID", currentExcursion.getVacationID());
                    intent.putExtra("title", currentExcursion.getTitle());
                    intent.putExtra("excursionDate", currentExcursion.getExcursionDate().getTime());
                    intent.putExtra("vacationTitle", mVacationTitle);
                    intent.putExtra("vacationStart", mVacationStart);
                    intent.putExtra("vacationEnd", mVacationEnd);

                    context.startActivity(intent);
                }
            });
            // todo do we wanna do anything with this? allow editing details?
        }
    }

    @NonNull
    @Override
    public ExcursionAdapter.ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView =mInflater.inflate(R.layout.general_list_item, parent, false);
        return new ExcursionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExcursionAdapter.ExcursionViewHolder holder, int position) {
        if (mExcursions != null) {
            Excursion current = mExcursions.get(position);

            SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
            formatter.setTimeZone(TimeZone.getTimeZone("UTC"));

            String dateString = formatter.format(current.getExcursionDate());

            holder.excursionItemView.setText(current.getTitle() + " - " + dateString);
        } else {
            holder.excursionItemView.setText("No excursions for this vacation.");
        }
    }

    @Override
    public int getItemCount() {
        if (mExcursions != null) {
            return mExcursions.size();
        } else return 0;
    }

    public void setmExcursions(List<Excursion> excursions) {
        mExcursions = excursions;
        notifyDataSetChanged();
    }
}

