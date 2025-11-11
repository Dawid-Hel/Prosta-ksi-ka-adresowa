package com.example.prostaksikaadresowa;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Button saveButton;
    private EditText contactInput;
    private EditText contactName;
    private TextView noteDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        saveButton = findViewById(R.id.saveButton);
        contactInput = findViewById(R.id.contactInput);
        noteDisplay = findViewById(R.id.notesDisplay);
        contactName = findViewById(R.id.contactName);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addNote();
            }
        });

        loadNotes();
    }


    private void addNote(){
        String contactText = contactInput.getText().toString();
        String nameText = contactName.getText().toString();
        if (contactText.isEmpty()){
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, nameText);
        values.put(DatabaseHelper.COLUMN_PHONE, contactText);

        db.insert(DatabaseHelper.TABLE_CONTACTS, null, values);
        db.close();

        contactName.setText("");
        contactInput.setText("");
        loadNotes();
    }

    private void loadNotes() {
        // Uzyskanie dostępu do bazy danych w trybie odczytu
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Zapytanie, które pobierze wszystkie dane z tabeli
        String[] projection = {DatabaseHelper.COLUMN_ID, DatabaseHelper.COLUMN_NAME, DatabaseHelper.COLUMN_PHONE};
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CONTACTS,
                projection,
                null, null, null, null, null
        );

        StringBuilder notes = new StringBuilder();
        while (cursor.moveToNext()) {
            String Name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE));
            notes.append(Name).append("\n");
            notes.append(phone).append("\n");
        }
        cursor.close();
        db.close();

        noteDisplay.setText(notes.toString());
    }
}