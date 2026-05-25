package com.najwanabdurrahman.recyclerviewb;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;

import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;

public class MainActivity extends AppCompatActivity {

    private FloatingActionButton addButton, refreshButton;
    private RecyclerView recyclerView1;

    private List<MahasiswaModel> mahasiswaModelList = new ArrayList<>();
    private MahasiswaAdapter ma;

    private TextView txtMahasiswaCount, txtSearch;
    private ImageButton btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initView();

        loadRecyclerView();
        initAddButton();
        initRefreshButton();
        initSearch();
    }

    private void initView() {
        recyclerView1 = findViewById(R.id.recyclerView1);
        txtMahasiswaCount = findViewById(R.id.txtMahasiswaCount);
        txtSearch = findViewById(R.id.txtSearch);
    }

    private void initSearch() {
        txtSearch.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View view, int keyCode, KeyEvent event) {

                String filterText = txtSearch.getText().toString();

                if (!filterText.isEmpty()) {
                    filter(filterText);
                } else {
                    loadRecyclerView();
                }

                return false;
            }
        });
    }

    private void filter(String text) {

        List<MahasiswaModel> filteredList = new ArrayList<>();

        for (MahasiswaModel item : mahasiswaModelList) {
            if (item.getNama().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "No Data Found", Toast.LENGTH_SHORT).show();
        } else {
            ma.filter(filteredList);
        }
    }

    private void loadRecyclerView() {

        AsyncHttpClient client = new AsyncHttpClient();

        String url = "https://stmikpontianak.cloud/011100862/tampilMahasiswa.php";

        client.get(url, new AsyncHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {

                Gson gson = new Gson();

                mahasiswaModelList = gson.fromJson(
                        new String(responseBody),
                        new TypeToken<List<MahasiswaModel>>() {}.getType()
                );

                recyclerView1.setLayoutManager(
                        new LinearLayoutManager(MainActivity.this)
                );

                ma = new MahasiswaAdapter(mahasiswaModelList);
                recyclerView1.setAdapter(ma);

                txtMahasiswaCount.setText(
                        "Total Mahasiswa : " + ma.getItemCount()
                );
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] bytes, Throwable error) {
                Toast.makeText(
                        MainActivity.this,
                        "Gagal mengambil data",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void initAddButton() {

        addButton = findViewById(R.id.addButton);

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(
                        MainActivity.this,
                        AddMahasiswaActivity.class
                );

                startActivity(intent);
            }
        });
    }

    private void initRefreshButton() {

        refreshButton = findViewById(R.id.refreshButton);

        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadRecyclerView();
            }
        });
    }
}