package com.chatapp;

import java.awt.BorderLayout;
import java.io.InputStream;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class GUIChatApp {

    static DatabaseReference ref;

    public static void main(String[] args) throws Exception {

        // FileInputStream serviceAccount =
        //         new FileInputStream("serviceAccountKey.json");
        InputStream serviceAccount =
            GUIChatApp.class.getClassLoader().getResourceAsStream("serviceAccountKey.json");

        FirebaseOptions options = new FirebaseOptions.Builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setDatabaseUrl("https://javachatapp-cd38e-default-rtdb.firebaseio.com/")
                .build();

        FirebaseApp.initializeApp(options);

        ref = FirebaseDatabase.getInstance().getReference("messages");

        String username = JOptionPane.showInputDialog("Enter your username");

        JFrame frame = new JFrame("Java Chat App");
        frame.setSize(400,500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextArea chatArea = new JTextArea();
        chatArea.setEditable(false);

        JTextField messageField = new JTextField();

        JButton sendButton = new JButton("Send");

        JScrollPane scroll = new JScrollPane(chatArea);

        frame.setLayout(new BorderLayout());
        frame.add(scroll, BorderLayout.CENTER);
        frame.add(messageField, BorderLayout.SOUTH);
        frame.add(sendButton, BorderLayout.EAST);

        frame.setVisible(true);

        ref.addChildEventListener(new ChildEventListener() {

            public void onChildAdded(DataSnapshot snapshot, String prev) {
                String msg = snapshot.getValue(String.class);
                chatArea.append(msg + "\n");
            }

            public void onChildChanged(DataSnapshot snapshot, String prev) {}
            public void onChildRemoved(DataSnapshot snapshot) {}
            public void onChildMoved(DataSnapshot snapshot, String prev) {}
            public void onCancelled(DatabaseError error) {}

        });

        sendButton.addActionListener(e -> {

            String msg = messageField.getText();

            if(!msg.isEmpty()) {

                String fullMessage = username + ": " + msg;

                ref.push().setValueAsync(fullMessage);

                messageField.setText("");

            }

        });

    }
}  

