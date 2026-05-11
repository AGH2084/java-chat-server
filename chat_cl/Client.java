package chat_cl;

import java.net.*;
import java.awt.*;
import java.io.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class Client {
    BufferedReader in;
    PrintWriter out;
    Socket socket;
    String name;
    Gui g;
    Client(JFrame f){
        init();
        g = new Gui(f);
    }
    class Gui{
        JTextArea serv;
        JTextField cl;
        JButton saveBtn;
        JButton usersBtn;
        JButton privateBtn;
        Gui (JFrame f){
            f.setLayout(new BorderLayout());
            serv = new JTextArea(20,10);
            serv.setEditable(false);
            serv.setBackground(new Color(230,230,230));
            serv.setFont(new Font("SANS_SERIF", Font.BOLD, 14));
            cl = new JTextField(30);
            saveBtn = new JButton("Save Chat");
            usersBtn = new JButton("Users");
            privateBtn = new JButton("Private Msg");
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topPanel.add(saveBtn);
            topPanel.add(usersBtn);
            topPanel.add(privateBtn);
            f.add("Center",new JScrollPane(serv));
            f.add("South",cl);
            f.add("North",topPanel);
            cl.addActionListener(new SrvL());
            saveBtn.addActionListener(new SaveL());
            usersBtn.addActionListener(new UsersL());
            privateBtn.addActionListener(new PrivateL());
            (new Rcv()).start();
        }
        class PrivateL implements ActionListener{
            public void actionPerformed(ActionEvent e){
                String recipient = JOptionPane.showInputDialog("Enter recipient username");
                if(recipient == null) return;
                recipient = recipient.trim();
                if(recipient.length() == 0) return;
                if(recipient.equalsIgnoreCase(name)) {
                    JOptionPane.showMessageDialog(null, "You cannot send a private message to yourself.");
                    return;
                }

                String msg = JOptionPane.showInputDialog("Enter private message");
                if(msg == null) return;
                msg = msg.trim();
                if(msg.length() == 0) return;

                out.println("/pm " + recipient + " " + msg);
            }
        }
        class UsersL implements ActionListener{
            public void actionPerformed(ActionEvent e){
                out.println("/users");
            }
        }
        class SaveL implements ActionListener{
            public void actionPerformed(ActionEvent e){
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Save chat transcript");
                chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
                int res = chooser.showSaveDialog(null);
                if(res != JFileChooser.APPROVE_OPTION) return;

                File file = chooser.getSelectedFile();
                if(!file.getName().toLowerCase().endsWith(".txt")) {
                    file = new File(file.getAbsolutePath() + ".txt");
                }

                try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                    writer.write(serv.getText());
                    JOptionPane.showMessageDialog(null, "Chat saved to: " + file.getAbsolutePath());
                }
                catch (IOException ex){
                    JOptionPane.showMessageDialog(null, "Could not save chat: " + ex.getMessage());
                }
            }
        }
        class SrvL implements ActionListener{
            public void actionPerformed(ActionEvent e){
                try{
                    String st=cl.getText();
                    send(st);
                    cl.setText("");
                }
                catch (Exception ex){
                    System.out.println("exception: "+ex);
                    System.out.println("closing...");
                    try{
                        socket.close();
                    }
                    catch (Exception expt){
                        System.out.println(expt);
                    }
                }
            }
        }
        class Rcv extends Thread{
            public void run(){
                for(;;){
                    try {         
                        sleep(400);
                    } catch (InterruptedException e){}
                    try{
                        serv.append(in.readLine()+"\n");
                        serv.setCaretPosition(serv.getDocument().getLength());            
                    } catch (IOException e1){break;}
                }
                System.out.println(" closing reading thread...");
                try{
                    socket.close();
                }
                catch (Exception expt){
                    System.out.println(expt);
                }
                System.exit(0);
            }
        }
    }
    public void init(){
        for(;;) {
            try{
                do{
                    name = JOptionPane.showInputDialog("Please enter your name");
                } while((name == null)|| (name.length()==0));
                String server = null;
                InetAddress addr = InetAddress.getByName(server);
                System.out.println("addr = " + addr);
                socket = new Socket(addr, 9393);
                System.out.println("socket = " + socket);
                in =  new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                // Output is automatically flushed
                // by PrintWriter:
                out = new PrintWriter(new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream())),true);
                out.println(name);     // sending client's name to the server
                String status = in.readLine();
                if("USERNAME_OK".equals(status)) return;

                JOptionPane.showMessageDialog(null, "Username is already taken. Please choose another one.");
                try{
                    socket.close();
                }
                catch (Exception expt){
                    System.out.println(expt);
                }
            }
            catch (java.net.ConnectException ce) {
                System.out.println("no server running - closing the client");
                System.exit (4);
            }
             catch (Exception e){
                System.out.println("exception: "+e);
                System.out.println("closing...");
                try{
                    socket.close();
                }catch (Exception e2){
                    System.out.println("no server running");
                    System.exit(5);
                }
            }
        }
    }
    void send(String s){
        if(s.length()==0){
            int quit = JOptionPane.showConfirmDialog(null, "Exit chat");
            if(quit == 0) {
                out.println("END");
                System.out.println("closing...");
                try{
                    socket.close();
                }
                catch (Exception expt){
                    System.out.println(expt);
                }
                System.exit(0);
            }
        }
        else out.println(name+": "+s);
    }
    public static void main(String[] args )throws IOException{
        JFrame frame =new JFrame();
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        Client cl = new Client(frame);
        frame.setTitle(cl.name + "  (empty line to exit)");
        frame.setSize(500,300);
        frame.setVisible(true);
    }
}