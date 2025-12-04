import java.net.*;
import java.io.*;
import java.util.*;

class ServerReceiver extends Thread
{
    DatagramSocket sock;
    Map<Integer,String>userInfo;

    ServerReceiver(DatagramSocket sock, Map<Integer,String>userInfo)
    {
        this.sock = sock;
        this.userInfo = userInfo;
    }

    public void run()
    {
        while(true)
        {
            try
            {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer,buffer.length);
                sock.receive(packet);

                String msg = new String(packet.getData(),0,packet.getLength());
                int port = packet.getPort();

                if(!userInfo.containsKey(port))
                {
                    userInfo.put(port,msg.trim());
                    System.out.println("User joined: " + msg);
                    continue;
                }

                String name = userInfo.get(port);
                String finalmsg = name + ": " + msg;

                System.out.println(finalmsg);

                for(int p: userInfo.keySet())
                {
                    if(p == port) continue;

                    DatagramPacket sendPacket = new DatagramPacket(
                        finalmsg.getBytes(),
                        finalmsg.length(),
                        InetAddress.getLocalHost(),
                        p
                    );

                    sock.send(sendPacket);
                }
            }
            catch(Exception e)
            {
                System.out.println("error in receiving packet" );
            }
        }
    }
}
public class Server 
{
    public static void main(String args[]) throws IOException
    {
        // 9999 everyone connected to this will be able to see message
        DatagramSocket sock = new DatagramSocket(9999);
        Map<Integer, String> userInfo = new HashMap<>();

        System.out.println("Server started...");
        new ServerReceiver(sock, userInfo).start();
    }
}
