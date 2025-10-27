package edu.uiuc.cs427app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.view.View;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import edu.uiuc.cs427app.R;

public class CityListAdapter extends RecyclerView.Adapter<CityListAdapter.CityViewHolder> {

    private ArrayList<String> cityNames;
    private Context context;
    private OnCityActionListener listener;

    public interface OnCityActionListener {
        void onViewWeather(int position, String cityName);
        void onViewMap(int position, String cityName);
        void onDeleteCity(int position, String cityName);
    }

    // Constructor for City item
    public CityListAdapter(Context ctx, ArrayList<String> cityNames, OnCityActionListener listener) {
        this.context = ctx;
        this.cityNames = cityNames;
        this.listener = listener;
    }

    // Connect CityListAdapter with item_city.xml layout
    @NonNull
    @Override
    public CityListAdapter.CityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.item_city, parent, false);

        return new CityListAdapter.CityViewHolder(view);
    }

    // Bind onClick listener to each button
    @Override
    public void onBindViewHolder(@NonNull CityListAdapter.CityViewHolder holder, int position) {
        String cityName = cityNames.get(position);

        holder.textView.setText(cityName);

        holder.weatherBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewWeather(position, cityName);
            }
        });

        holder.mapBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewMap(position, cityName);
            }
        });

        holder.deleteBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteCity(position, cityName);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cityNames != null ? cityNames.size() : 0;
    }

    // Connect each component (text form and buttons) with the layout ID
    public static class CityViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        ImageButton weatherBtn;
        ImageButton mapBtn;
        ImageButton deleteBtn;

        public CityViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.tvCityName);
            weatherBtn = itemView.findViewById(R.id.btnViewWeather);
            mapBtn = itemView.findViewById(R.id.btnViewMap);
            deleteBtn = itemView.findViewById(R.id.btnDeleteCity);
        }
    }
}
