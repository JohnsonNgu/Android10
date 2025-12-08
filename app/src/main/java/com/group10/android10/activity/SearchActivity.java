package com.group10.android10.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.group10.android10.R;
import com.group10.android10.model.Photo;
import com.group10.android10.model.PhotoLibrary;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class SearchActivity extends AppCompatActivity {
    private final PhotoLibrary library = PhotoLibrary.getInstance();

    RecyclerView recyclerView;
    SearchAdapter searchAdapter;
    AutoCompleteTextView autoCompleteTextView;
    ArrayAdapter<String> arrayAdapter;
    List<String> tags;

    List<String> searchKeys = new ArrayList<>() {{
        add("location=");
        add("person=");
        add("*=");
    }};
    List<String> suggestions = new ArrayList<>();

    Set<String> locationValues = library.getAllTagLocationValues();
    Set<String> personValues = library.getAllTagPersonValues();
    Set<String> allValues = library.getAllTagValues();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.search_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.search), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tags = library.getAllTags().stream().toList();

        recyclerView = findViewById(R.id.search_recycler_view);

        autoCompleteTextView = findViewById(R.id.search_search_view);
        arrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_activated_1, suggestions);
        autoCompleteTextView.setAdapter(arrayAdapter);

        autoCompleteTextView.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {}

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s.toString().toLowerCase();
                updateAdapter(text);
                if (completedQuery(text)) {
                    updatePhotos(text);
                }
            }
        });

        autoCompleteTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = autoCompleteTextView.getText().toString().toLowerCase();
                updateAdapter(text);
                if (completedQuery(text)) {
                    updatePhotos(text);
                }
            }
        });

        GridLayoutManager gridLayoutManager = new GridLayoutManager(SearchActivity.this, 2);
        recyclerView.setLayoutManager(gridLayoutManager);

        searchAdapter = new SearchAdapter(this);
        recyclerView.setAdapter(searchAdapter);
    }

    private void updateAdapter(String text) {

        arrayAdapter.clear();

        // KEY 1
        if (!text.contains("=")) {
            arrayAdapter.addAll(searchKeys);
            arrayAdapter.notifyDataSetChanged();
            return;
        }

        // VALUE 1
        if (!text.contains(" and ") && !text.contains(" or ")) {
            String[] parts = text.split("=", 2);
            String key = parts[0].toLowerCase();
            String value = parts.length > 1 ? parts[1].toLowerCase() : "";

            if (key.equals("location")) {
                for (String location : locationValues) {
                    if (location.startsWith(value)) {
                        arrayAdapter.add(key + "=" + location);
                    }
                }
            }

            if (key.equals("person")) {
                for (String person : personValues) {
                    if (person.startsWith(value)) {
                        arrayAdapter.add(key + "=" + person);
                    }
                }
            }

            if (key.equals("*")) {
                for (String all : allValues) {
                    if (all.startsWith(value)) {
                        arrayAdapter.add(key + "=" + all);
                    }
                }
            }

            arrayAdapter.add(key + "=" + "*");
            arrayAdapter.notifyDataSetChanged();
            return;
        }

        // KEY 2
        if (!(text.split("=").length == 3) && !(text.lastIndexOf("=") == text.length() - 1)) {
            int lastSpace = text.lastIndexOf(" ");
            String completedQuery = text.substring(0, lastSpace + 1);
            for (String key : searchKeys) {
                arrayAdapter.add(completedQuery + key);
            }
            arrayAdapter.notifyDataSetChanged();
            return;
        }

        // VALUE 2
        String[] parts = text.split("=", 3);
        String completedQuery = parts[0].toLowerCase() + "=" + parts[1].toLowerCase() + "=";
        String key = completedQuery.substring(completedQuery.lastIndexOf(" ") + 1, completedQuery.length());
        String value = parts.length > 2 ? parts[2].toLowerCase() : "";

        if (key.equals("location=")) {
            for (String location : locationValues) {
                if (location.startsWith(value)) {
                    arrayAdapter.add(completedQuery + location);
                }
            }
        }

        if (key.equals("person=")) {
            for (String person : personValues) {
                if (person.startsWith(value)) {
                    arrayAdapter.add(completedQuery + person);
                }
            }
        }

        if (key.equals("*=")) {
            for (String all : allValues) {
                if (all.startsWith(value)) {
                    arrayAdapter.add(completedQuery + all);
                }
            }
        }

        arrayAdapter.add(completedQuery + "*");

        arrayAdapter.notifyDataSetChanged();
    }

    private boolean completedQuery(String query) {
        int potentialTags = 1;


        if (query.contains(" and ") || query.contains(" or ")) {
            potentialTags = 2;
        }

        if (potentialTags == 2) {
            String[] tags = null;
            if (query.contains(" and ")) {
                tags = query.split(" and ");
            } else if (query.contains(" or ")) {
                tags = query.split(" or ");
            }
            if (tags == null || tags.length < 2) {
                return false;
            }
            boolean tag1Check = SearchPredicate.isPair.test(tags[0]);
            boolean tag2Check = SearchPredicate.isPair.test(tags[1]);
            return tag1Check && tag2Check;
        }

        return SearchPredicate.isPair.test(query);

    }

    private void updatePhotos(String query) {
        List<Photo> photos = new ArrayList<>();
        String[] tags = query.split("=");
        String key1;
        String value1;
        String key2;
        String value2;
        String conjunction;
        if (tags.length == 2) {
            key1 = tags[0];
            value1 = tags[1];
            library.getAllPhotos().forEach(photo -> {
                if (photo.hasTag(key1,value1)) {
                    photos.add(photo);
                }
            });
        } else if (tags.length == 3) {
            key1 = tags[0];
            value2 = tags[2];
            if (tags[1].contains(" and ")) {
                String[] otherTags = tags[1].split(" and ");
                value1 = otherTags[0];
                key2 = otherTags[1];
                conjunction = "and";
            } else if (tags[1].contains(" or ")) {
                String[] otherTags = tags[1].split(" or ");
                value1 = otherTags[0];
                key2 = otherTags[1];
                conjunction = "or";
            } else {
                return;
            }

            library.getAllPhotos().forEach(photo -> {
                switch (conjunction) {
                    case "and":
                        if (photo.hasTag(key1,value1) && photo.hasTag(key2,value2)) {
                            photos.add(photo);
                        }
                        break;
                    case "or":
                        if (photo.hasTag(key1,value1) || photo.hasTag(key2,value2)) {
                            photos.add(photo);
                        }
                        break;
                }
            });

        }


        searchAdapter.updateView(photos);
    }

    public void onBackButtonPressed(View view) {
        finish();
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

}
