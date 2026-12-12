package Thread_Functions;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
//questo file deve essere importato inseme a server.java nel PC server
import java.util.concurrent.TimeUnit;


public class Client_handler implements Runnable {
    //dichiaro i messaggi predefiniti ch fanno cose

    private final int Data_Length_Lenght = 4;
    public final String New_Line_Divider_Symbol = "~";
    public final String Exit_Lobby_Msg = "[Chiudi la lobby idiota]";
    public final String First_Client_Joined_Msg = "[Sei il primo player a joinare]";
    public final String Show_Client_Answers_Msg = "[Vai ai risultati perche hanno finito tutti]";
    public final String A_Client_Answered_Msg = "[Un client ha risposto a tutte le domande]";
    public final String All_Clients_Judged_Msg = "[Tutti i client hanno dato il proprio giudizio, dio mio fammi finire velocemente questo programma che son qui da troppe ore]";

    //i character da NON usare nelle risposte sono [] e la tilde, NON connettere più di 10 persone oppure esplode e non puoi mettere piu di 10 domande

    Socket Client_Sock;
    volatile String Received_String = "";
    volatile String Send_String = "";
    public Client_handler(Socket Client_Sock){
        this.Client_Sock = Client_Sock;
    }
    @Override
    public void run() {
        String Client_IP = null;
        try{
            Client_IP = Client_Sock.getInetAddress().getHostAddress();
            BufferedReader Client_Reader = new BufferedReader(new InputStreamReader(Client_Sock.getInputStream()));
            while(true){
                char[] Reader_Buffer = new char[1024];

                Client_Reader.read(Reader_Buffer);

                if(!Reader_Buffer.toString().equals("") && Reader_Buffer.toString() != null){
                    Received_String = "";
                    String Received_String_Lenght_Str = "0";

                    for(int i = 0; i < Data_Length_Lenght; i++){
                        Received_String_Lenght_Str += Reader_Buffer[i];
                    }

                    int Received_String_Lenght_Int = Integer.parseInt(Received_String_Lenght_Str);

                    for(int i = Data_Length_Lenght; i < Received_String_Lenght_Int+Data_Length_Lenght; i++){
                        Received_String += Reader_Buffer[i];
                    }
                }
            }
        }
        catch(IOException e){
            System.err.print("[Fatal Error with client " + Client_IP + " Disconnecting...");
            throw new RuntimeException(e);
        }
    }

    public String Get_Input(){
        return Received_String;
    }

    public void Send(String Output){
        String Client_IP = null;
        try{
            //IMPORTANTE: PrintWriter manda dati solo se fai flush, aggiungi true come secondo parametro per l'auto flush
            Client_IP = Client_Sock.getInetAddress().getHostAddress();
            PrintWriter Server_Writer = new PrintWriter(Client_Sock.getOutputStream());
            String Output_Lenght = Integer.toString(Output.length());
            for(int i = 0; i < Data_Length_Lenght-Integer.toString(Output.length()).length(); i++){
                Output_Lenght = "0" + Output_Lenght;
            }
            Output = Output_Lenght + Output;
            
            Server_Writer.println(Output);
            Server_Writer.flush();
            //per evitare errori per la quale il client riceve 2 messaggi diversi troppo velocemente usa sleep
            TimeUnit.MILLISECONDS.sleep(100);
        }
        catch (InterruptedException e){
            throw new RuntimeException(e);
        }
        catch(IOException e){
            System.err.print("[Fatal Error with client " + Client_IP + " Disconnecting...");
            throw new RuntimeException(e);
        }
    }

    public void Close_Socket(){
        try {
            Client_Sock.close();
        } catch (IOException e) {
            System.err.print("[Fatal Error with client " + " Disconnecting...");
            throw new RuntimeException(e);
        }
    }
}
