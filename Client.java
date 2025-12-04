import java.io.*;
import java.net.*;
import java.util.*;

class Receiver extends Thread
{
    DatagramSocket sock;

    Receiver(DatagramSocket sock)
    {
        this.sock = sock;
    }
    
    public void run()
    {
        try
        {
            while(true) {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                sock.receive(packet);

                String message = new String(packet.getData(), 0, packet.getLength());
                System.out.println("\n" + message);
                System.out.print("You: ");
            }
        }
        catch(Exception e)
        {
            System.out.println("Receiver Stopped..!");
        }

    }
}

class Sender extends Thread
{
    DatagramSocket sock;
    InetAddress serverAddress;
    int serverPort;

    Sender(DatagramSocket sock, InetAddress serverAddress, int serverPort)
    {
        this.sock = sock;
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
    }

    public void run()
    {
        try
        {
            Scanner sc = new Scanner(System.in);
            while(true)
            {
                System.out.print("You: ");
                String msg = sc.nextLine();

                DatagramPacket packet = new DatagramPacket(
                    msg.getBytes(),
                    msg.length(),
                    serverAddress,
                    serverPort
                );
                sock.send(packet);
            }
        }
        catch(Exception e)
        {
            System.out.println("Sender Stopped");
        }
    }
}

class Client
{
    public static void main(String args[]) throws IOException
    {
        Scanner sc = new Scanner(System.in);
        
        System.out.println("Enter your name: ");
        String name = sc.nextLine();

        DatagramSocket sock = new DatagramSocket();
        InetAddress serverAddress = InetAddress.getByName("localhost");
        int serverPort = 9999;

        DatagramPacket namePacket = new DatagramPacket(
            name.getBytes(),
            name.length(),
            serverAddress,
            serverPort
        );

        sock.send(namePacket);

        System.out.println("Connected to group chat!");

        new Receiver(sock).start();
        new Sender(sock, serverAddress, serverPort).start();
    }
}