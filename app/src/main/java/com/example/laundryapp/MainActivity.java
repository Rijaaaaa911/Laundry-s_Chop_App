package com.example.laundryapp;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etName, etPhone, etAddress, etWeight, etReceiveDate, etReturnDate, etDescription;
    Button btnSubmit;
    Spinner spinnerJenisPaket, spinnerIsiPaket;

    String selectedJenisPaket = "";
    String selectedIsiPaket = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard);

        // Inisialisasi elemen UI
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        etWeight = findViewById(R.id.etWeight);
        etReceiveDate = findViewById(R.id.etReceiveDate);
        etReturnDate = findViewById(R.id.etReturnDate);
        etDescription = findViewById(R.id.etDescription);
        btnSubmit = findViewById(R.id.btnSubmit);
        spinnerJenisPaket = findViewById(R.id.spinnerJenisPaket);
        spinnerIsiPaket = findViewById(R.id.spinnerIsiPaket);

        setupSpinners();
        btnSubmit.setOnClickListener(v -> kirimData());
    }

    private void setupSpinners() {
        // Isi spinner utama (jenis paket)
        String[] jenisPaketList = {"Pilih Jenis Paket", "Cuci Komplit", "Dry Clean", "Satu Cucian"};
        ArrayAdapter<String> adapterJenis = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, jenisPaketList);
        adapterJenis.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerJenisPaket.setAdapter(adapterJenis);

        // Listener spinner jenis paket
        spinnerJenisPaket.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedJenisPaket = parent.getItemAtPosition(position).toString();
                updateIsiPaketSpinner(selectedJenisPaket);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Listener spinner isi paket
        spinnerIsiPaket.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedIsiPaket = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateIsiPaketSpinner(String jenisPaket) {
        ArrayList<String> isiPaketList = new ArrayList<>();

        switch (jenisPaket) {
            case "Cuci Komplit":
                isiPaketList.add("Cuci Komplit Reguler");
                isiPaketList.add("Cuci Komplit Kilat");
                isiPaketList.add("Cuci Komplit Express");
                break;

            case "Dry Clean":
                isiPaketList.add("Cuci Kering Reguler");
                isiPaketList.add("Cuci Kering Kilat");
                isiPaketList.add("Cuci Kering Express");
                break;

            case "Satu Cucian":
                isiPaketList.add("Jaket Kulit");
                isiPaketList.add("Jaket Non Kulit");
                isiPaketList.add("Boneka Mini");
                isiPaketList.add("Boneka Kecil");
                isiPaketList.add("Boneka Sedang");
                isiPaketList.add("Boneka Besar");
                isiPaketList.add("Sejadah");
                isiPaketList.add("Selimut");
                isiPaketList.add("Keset");
                break;

            default:
                isiPaketList.add("Pilih jenis paket terlebih dahulu");
        }

        ArrayAdapter<String> adapterIsi = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, isiPaketList);
        adapterIsi.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerIsiPaket.setAdapter(adapterIsi);
    }

    private void kirimData() {
        String URL = "http://10.157.115.139/rumah_laundry/api.php";

        // Validasi data sebelum dikirim
        if (etName.getText().toString().isEmpty() ||
                etPhone.getText().toString().isEmpty() ||
                etAddress.getText().toString().isEmpty() ||
                etWeight.getText().toString().isEmpty() ||
                etReceiveDate.getText().toString().isEmpty() ||
                etReturnDate.getText().toString().isEmpty() ||
                etDescription.getText().toString().isEmpty() ||
                selectedJenisPaket.equals("Pilih Jenis Paket") ||
                selectedIsiPaket.isEmpty()) {

            Toast.makeText(this, "Harap isi semua data terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kirim data pakai Volley
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                response -> Toast.makeText(MainActivity.this, "Respon: " + response, Toast.LENGTH_LONG).show(),
                error -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show()) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nama_pelanggan", etName.getText().toString());
                params.put("no_telp", etPhone.getText().toString());
                params.put("alamat", etAddress.getText().toString());
                params.put("jenis_paket", selectedJenisPaket);
                params.put("paket", selectedIsiPaket);
                params.put("berat", etWeight.getText().toString());
                params.put("tgl_masuk", etReceiveDate.getText().toString());
                params.put("tgl_keluar", etReturnDate.getText().toString());
                params.put("keterangan", etDescription.getText().toString());
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }
}
