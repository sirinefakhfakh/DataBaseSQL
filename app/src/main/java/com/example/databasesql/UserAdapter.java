package com.example.databasesql;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList;
    private List<User> userListFull;

    public UserAdapter(List<User> userList) {
        this.userList = userList;
        this.userListFull = new ArrayList<>(userList);
    }

    public void updateList(List<User> newList) {
        this.userList = newList;
        this.userListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.textViewUser.setText(user.toString());

        holder.itemView.setOnClickListener(v -> {
            String[] options = {"Modifier", "Supprimer"};
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Action")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            Intent intent = new Intent(v.getContext(), UpdateActivity.class);
                            intent.putExtra("userId", user.getId());
                            intent.putExtra("userName", user.getName());
                            intent.putExtra("userEmail", user.getEmail());
                            intent.putExtra("userPhone", user.getPhone());
                            v.getContext().startActivity(intent);
                        } else if (which == 1) {
                            deleteUser(v.getContext(), user, holder.getAdapterPosition());
                        }
                    })
                    .show();
        });
    }

    private void deleteUser(Context context, User user, int position) {
        try {
            SQLiteDatabase db = context.openOrCreateDatabase("mydb.db", Context.MODE_PRIVATE, null);
            db.execSQL("DELETE FROM users WHERE id = ?", new Object[]{user.getId()});
            db.close();

            userList.remove(position);
            userListFull.remove(user); // Sync full list too
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, userList.size());

            Toast.makeText(context, "Utilisateur supprimé", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(context, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public void filter(String text) {
        List<User> filteredList = new ArrayList<>();
        for (User user : userListFull) {
            if (user.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(user);
            }
        }
        userList = filteredList;
        notifyDataSetChanged();
    }

    public void sortAlphabetically() {
        Collections.sort(userList, new Comparator<User>() {
            @Override
            public int compare(User u1, User u2) {
                return u1.getName().compareToIgnoreCase(u2.getName());
            }
        });
        notifyDataSetChanged();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView textViewUser;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewUser = itemView.findViewById(R.id.textViewUser);
        }
    }
}