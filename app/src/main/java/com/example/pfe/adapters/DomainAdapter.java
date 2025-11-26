package com.example.pfe.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pfe.R;
import com.example.pfe.SearchActivity;
import com.example.pfe.models.DomainStats;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class DomainAdapter extends RecyclerView.Adapter<DomainAdapter.DomainViewHolder> {

    private Context context;
    private List<DomainStats> domainList;

    public DomainAdapter(Context context) {
        this.context = context;
        this.domainList = new ArrayList<>();
    }

    public void setDomains(List<DomainStats> domains) {
        this.domainList = domains;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DomainViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_domain_card, parent, false);
        return new DomainViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DomainViewHolder holder, int position) {
        DomainStats domain = domainList.get(position);
        holder.bind(domain);
    }

    @Override
    public int getItemCount() {
        return domainList.size();
    }

    class DomainViewHolder extends RecyclerView.ViewHolder {

        private MaterialCardView cardView;
        private LinearLayout llDomainContent;
        private TextView tvDomainName;
        private TextView tvDomainOffers;

        public DomainViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = (MaterialCardView) itemView;
            llDomainContent = itemView.findViewById(R.id.ll_domain_content);
            tvDomainName = itemView.findViewById(R.id.tv_domain_name);
            tvDomainOffers = itemView.findViewById(R.id.tv_domain_offers);
        }

        public void bind(DomainStats domain) {
            if (tvDomainName != null)
                tvDomainName.setText(domain.getDomain());
            if (tvDomainOffers != null) {
                String offers = domain.getCount() + " " + context.getString(R.string.offres);
                tvDomainOffers.setText(offers);
            }

            // Set background color based on domain
            int color = getDomainColor(domain.getDomain());
            if (cardView != null)
                cardView.setCardBackgroundColor(color);
            if (llDomainContent != null)
                llDomainContent.setBackgroundColor(color);

            // Set click listener to search jobs in this domain
            if (cardView != null) {
                cardView.setOnClickListener(v -> {
                    Intent intent = new Intent(context, SearchActivity.class);
                    intent.putExtra("domain", domain.getDomain());
                    context.startActivity(intent);
                });
            }
        }

        private int getDomainColor(String domainName) {
            if (domainName == null)
                return context.getResources().getColor(R.color.primary_blue, context.getTheme());

            switch (domainName.toLowerCase()) {
                case "informatique":
                    return context.getResources().getColor(R.color.domain_informatique, context.getTheme());
                case "marketing":
                    return context.getResources().getColor(R.color.domain_marketing, context.getTheme());
                case "finance":
                    return context.getResources().getColor(R.color.domain_finance, context.getTheme());
                case "génie":
                case "genie":
                    return context.getResources().getColor(R.color.domain_genie, context.getTheme());
                default:
                    return context.getResources().getColor(R.color.primary_blue, context.getTheme());
            }
        }
    }
}
