package gui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;


public class ErrorMessage extends Dialog {

    public ErrorMessage(Frame parent,  String message) {
        super(parent, "Exception", true);

        setLayout(new BorderLayout());
        setSize(200, 100);

        Label messageLabel = new Label(message, Label.CENTER);
        messageLabel.setForeground(Color.RED);
        messageLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        add(messageLabel, BorderLayout.CENTER);

        Button okButton = new Button("OK");
        Panel southPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        southPanel.add(okButton);
        add(southPanel, BorderLayout.SOUTH);

        okButton.addActionListener(e -> dispose());


        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setLocationRelativeTo(parent);
    }


    public void display() {
        setVisible(true);
    }
}