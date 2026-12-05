import Thread_Functions.Client_handler;
import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.lang.*;

public class Client {

    public static void main(String[] args){
        try(var ClientSock = new java.net.Socket()){
            final int CLIENTPORT = 2555;
            final String CLIENTIP = InetAddress.getLocalHost().getHostAddress();
            final InetSocketAddress CLIENTADDRESS = new InetSocketAddress(CLIENTIP, CLIENTPORT);
            ClientSock.bind(CLIENTADDRESS);
            //      Input da scambiare con interfaccia grafica
            Scanner Input = new Scanner(System.in);
            System.out.println("inserisci il port del pc");
            int ServerPort = Input.nextInt();
            System.out.println("inserisci l'ip del pc");
            String ServerIp = Input.next();
            final InetSocketAddress SERVERADDRESS = new InetSocketAddress(ServerIp, ServerPort);
            
            ClientSock.connect(SERVERADDRESS);
            
            //IMPORTANTE: PrintWriter manda dati solo se fai flush, aggiungi true come secondo parametro per l'auto flush

            Client_handler Server_Handler_Class = new Client_handler(ClientSock);
            Thread Server_Handler_Thread = new Thread(Server_Handler_Class);
            Server_Handler_Thread.start();

            //FASE 1: Lobby
            String Received_String = "";
            Received_String = "";

            //IMPORTANTE AVVERTENZA BESTEMMIE VOLANTI NON PUOI DIRE String1 == String2 DEVI DIRE String1.equals(String2)
            while (!Received_String.equals(Server_Handler_Class.Exit_Lobby_Msg)){
                Received_String = Server_Handler_Class.Get_Input();
                

                if(!Received_String.equals(Server_Handler_Class.First_Client_Joined_Msg)){
                    System.out.println("Sei il primo client ad essere entrato, quante persone giocheranno oggi?");
                    String To_send;
                    To_send = Input.next();
                    //Non funziona da sistemare da fixare
                    for(int i = 0; i < To_send.length()-1; i++){
                        if(Character.isDigit(To_send.toCharArray()[i]) == false){
                            //hai messo come numero una stringa idiota
                            System.out.println("hai messo come numero una stringa idiota");
                        }
                    }

                }
            }


        } catch (IOException e){
            throw new RuntimeException(e);
        }
    }
}