package com.example.pfe.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pfe.JobDetailActivity;
import com.example.pfe.R;
import com.example.pfe.models.Job;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    private Context context;
    private List<Job> jobList;

    public JobAdapter(Context context) {
        this.context = context;
        this.jobList = new ArrayList<>();
    }

    public void setJobs(List<Job> jobs) {
        this.jobList = jobs;
        notifyDataSetChanged();
    }

    public void addJobs(List<Job> jobs) {
        this.jobList.addAll(jobs);
        notifyDataSetChanged();
    }

    public void clearJobs() {
        this.jobList.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_job_card, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        Job job = jobList.get(position);
        holder.bind(job);
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    class JobViewHolder extends RecyclerView.ViewHolder {

        private MaterialCardView cardView;
        private TextView tvJobTitle;
        private TextView tvCompanyName;
        private TextView tvLocation;
        private TextView tvDuration;
        private TextView tvCategory;
        private TextView tvNewTag;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = itemView.findViewById(R.id.card_job);
            tvJobTitle = itemView.findViewById(R.id.tv_job_title);
            tvCompanyName = itemView.findViewById(R.id.tv_company_name);
            tvLocation = itemView.findViewById(R.id.tv_location);
            tvDuration = itemView.findViewById(R.id.tv_duration);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvNewTag = itemView.findViewById(R.id.tv_new_tag);
        }

        public void bind(Job job) {
            if (tvJobTitle != null)
                tvJobTitle.setText(job.getTitle());
            if (tvCompanyName != null && job.getCompany() != null) {
                tvCompanyName.setText(job.getCompany().getName());
            }
            if (tvLocation != null)
                tvLocation.setText(job.getLocation());
            if (tvDuration != null) {
                String duration = job.getDuration() + " " + context.getString(R.string.mois);
                tvDuration.setText(duration);
            }
            if (tvCategory != null)
                tvCategory.setText(job.getCategory());

            // Show "NEW" tag if job is recent (less than 7 days old)
            if (tvNewTag != null) {
                if (job.isNew()) {
                    tvNewTag.setVisibility(View.VISIBLE);
                } else {
                    tvNewTag.setVisibility(View.GONE);
                }
            }

            // Set click listener to open job details
            if (cardView != null) {
                cardView.setOnClickListener(v -> {
                    Intent intent = new Intent(context, JobDetailActivity.class);
                    intent.putExtra("job_id", job.getId()); // Pass as String
                    context.startActivity(intent);
                });
            }
        }
    }
}
