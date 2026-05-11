package chat_srv;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

class Client{
    String name;
    PrintWriter pw;
    Client(String name, PrintWriter p){
        this.name = name;
        this.pw =p;
    }
}
class Clients{
    private ArrayList<Client>  cl;
    public Clients(){
        cl = new ArrayList<Client>(10);
    }
    public synchronized Client addUniqueClient(String name, PrintWriter out){
        Iterator<Client> itr = cl.iterator();
        while(itr.hasNext()) {
            Client c = itr.next();
            if(c.name.equalsIgnoreCase(name)) return null;
        }
        Client c = new Client(name, out);
        cl.add(c);
        return c;
    }
    public synchronized void addC(Client c){
        cl.add(c);
    }
    public synchronized void rmvC(Client c){
        cl.remove(c);
    }
    public synchronized void sendC(String s){
        Iterator<Client> itr = cl.iterator();
        while(itr.hasNext()) {
            PrintWriter p=(PrintWriter)(itr.next().pw);
            p.println(s);
        }       
    }
    public synchronized int nCl(){
        return cl.size();
    }
    public synchronized String usersList(){
        if(cl.size() == 0) return "(none)";
        StringBuilder users = new StringBuilder();
        Iterator<Client> itr = cl.iterator();
        while(itr.hasNext()) {
            Client c = itr.next();
            users.append(c.name);
            if(itr.hasNext()) users.append(", ");
        }
        return users.toString();
    }
    public synchronized boolean sendPrivate(String recipient, String msg){
        Iterator<Client> itr = cl.iterator();
        while(itr.hasNext()) {
            Client c = itr.next();
            if(c.name.equals(recipient)) {
                c.pw.println(msg);
                return true;
            }
        }
        return false;
    }

}
//...............................................................
class ServeOneClient implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Client cl;
    Clients clt;
    public ServeOneClient(Socket s,Clients clt)  throws IOException {
        socket = s;
        this.clt =clt;
        in = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream()));
        // Enable auto-flush:
            out = new PrintWriter( new BufferedWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream()
                            )
                    ),
                    true);
            // If any of the above calls throw an
            // exception, the caller is responsible for
            // closing the socket. Otherwise the thread
            // will close it.
            String name = in.readLine();      // reading the client name
            if(name == null) throw new IOException("No username received");
            name = name.trim();
            if(name.length() == 0) {
                out.println("USERNAME_TAKEN");
                throw new IOException("Empty username");
            }
            cl = clt.addUniqueClient(name, out);
            if(cl == null) {
                out.println("USERNAME_TAKEN");
                throw new IOException("Username already taken");
            }
            out.println("USERNAME_OK");
    }
    public void run() {
        System.out.println("join a new client "+ cl.name+ " - total number "+ clt.nCl());
        clt.sendC(" join a new client "+ cl.name  + ". Total number clients "+clt.nCl());     //informing the clients for new participant
        try {
            while (true) {
                String str = in.readLine();
                if (str.equals("END")) break;
                if (str.equals("/users")) {
                    out.println("Connected users: " + clt.usersList());
                    continue;
                }
                if (str.startsWith("/pm ")) {
                    String[] parts = str.split(" ", 3);
                    if(parts.length < 3 || parts[1].length() == 0 || parts[2].length() == 0) {
                        out.println("Usage: /pm <user> <message>");
                        continue;
                    }
                    String recipient = parts[1];
                    String message = parts[2];
                    if(recipient.equalsIgnoreCase(cl.name)) {
                        out.println("You cannot send private messages to yourself.");
                        continue;
                    }
                    boolean delivered = clt.sendPrivate(recipient, "(private) " + cl.name + ": " + message);
                    if(delivered) out.println("(private to " + recipient + ") " + message);
                    else out.println("User not found: " + recipient);
                    continue;
                }
                System.out.println(str);
                clt.sendC(str);
            }

        } catch (IOException e) {  }
        finally {
            try {
                clt.rmvC(cl);
                System.out.println("disconect client "+cl.name + ". Total number "+clt.nCl());
                clt.sendC("disconecting client "+ cl.name + ". Total number clients connected "+clt.nCl());
                socket.close();
            } catch(IOException e) {}
        }
    }
}
//................................................................................
public class ChatSrv {
    static final int PORT = 9393;      //server port
    static final int THREAD_POOL_SIZE = 20;
    public static void main(String[] args) throws IOException {
        ServerSocket s = null;
        ExecutorService pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        try{
            s = new ServerSocket(PORT);
        }
        catch(java.net.BindException be) {
            System.out.println("There is another server running on this port");
            System.exit(1);
        }
        System.out.println("Server Started");
        Clients clt = new Clients();
        try {
            while(true) {
                // Blocks until a connection occurs:
                Socket socket = s.accept();
                try {
                    pool.execute(new ServeOneClient(socket,clt));
                } catch(IOException e) {
                    // If it fails, close the socket,
                    // otherwise the thread will close it:
                    socket.close();
                } catch(RejectedExecutionException e) {
                    socket.close();
                }
            }
        } finally {
            pool.shutdown();
            s.close();
        }
    }
}