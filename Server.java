import Thread_Functions.Client_handler;
import  java.io.*;
import java.net.*;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

//questo file deve essere importato inseme a Client_handler.java nel PC server


public class Server {
    static public void Send_To_All_Clients(Client_handler[] Client_Handler_Class_List, String Msg){
        for(int i = 0; i < Client_Handler_Class_List.length; i++){
            Client_Handler_Class_List[i].Send(Msg);
        }
    }

    public static void main(String[] args){
        try(var ServerSock = new java.net.ServerSocket()){
            Scanner Input = new Scanner(System.in);
            Random Random_Generator = new Random();


            final int SERVERPORT = 7777;
            final String SERVERIP = InetAddress.getLocalHost().getHostAddress();
            final InetSocketAddress SERVERADDRESS = new InetSocketAddress(SERVERIP, SERVERPORT);
            System.out.println("[Server starting on Address " + SERVERIP + ":" + SERVERPORT + "]");
            ServerSock.bind(SERVERADDRESS);
            //lista delle classi che gestiscono i client, questa è la lista delle istanze della classe Client_Handler, le cui variabili vengono aggiornate in base al relativo thread, e quindi da qui puoi ottenere tutte le variabili delle istanze tramite dei getter
            Client_handler[] Client_Handler_Class_List = new Client_handler[1];
            Client_handler[] Client_Handler_Class_List_Copy = new Client_handler[0];
            //lista dei THREAD di ogni client, di fatto runna solo la funzione run in un thread a parte e non contiene la classe intera
            Thread[] Client_Thread_List = new Thread[1];
            Thread[] Client_Thread_List_Copy;
            String Received_String = "";

            //FASE 1: Accept Loop e lobby
            //detto anche controlla chi si vuole unire, dai al primo player la possibilità di vedere quanti giocatori sono connessi e quando partire
            
            //Aggiungo il primo client e gli chiedo quanta gente deve unirsi
            Socket ClientSock = ServerSock.accept();
            System.out.println("[Connected to client: " + ClientSock.getInetAddress().getHostAddress() + "]");
            Client_handler Handler_Class = new Client_handler(ClientSock);
            Thread Handler_Thread = new Thread(Handler_Class);

            Client_Handler_Class_List[0] = Handler_Class;
            Client_Thread_List[0] = Handler_Thread;
            Client_Thread_List[0].start();

            Client_Handler_Class_List[0].Send(Client_Handler_Class_List[0].First_Client_Joined_Msg);







            Received_String = Client_Handler_Class_List[0].Get_Input();

            while(Received_String.equals("")){Received_String = Client_Handler_Class_List[0].Get_Input();}
            

            int Max_Lobby_Players = Integer.parseInt(Received_String);

            System.out.println("Max players: " + Max_Lobby_Players);

            Send_To_All_Clients(Client_Handler_Class_List, Integer.toString(Client_Handler_Class_List.length));

            while(Max_Lobby_Players > Client_Handler_Class_List.length) {
                ClientSock = ServerSock.accept();
                System.out.println("[Connected to client: " + ClientSock.getInetAddress().getHostAddress() + "]");
                Handler_Class = new Client_handler(ClientSock);
                Handler_Thread = new Thread(Handler_Class);

                //blocco di codice per aumentare la lunghezza delle liste di 1
                Client_Thread_List_Copy = Client_Thread_List.clone();
                Client_Handler_Class_List_Copy = Client_Handler_Class_List.clone();
                Client_Thread_List = new Thread[Client_Thread_List.length+1];
                Client_Handler_Class_List = new Client_handler[Client_Handler_Class_List.length+1];
                //le due liste devono forzatamente avere lo stesso numero di slot
                for(int i = 0; i < Client_Thread_List_Copy.length; i++){
                    Client_Thread_List[i] = Client_Thread_List_Copy[i];
                    Client_Handler_Class_List[i] = Client_Handler_Class_List_Copy[i];
                }

                //setta l'ultimo slot delle liste all'ultimo client che si è unito e fai partire il thread
                Client_Thread_List[Client_Thread_List.length-1] = Handler_Thread;
                Client_Handler_Class_List[Client_Handler_Class_List.length-1] = Handler_Class;
                Client_Thread_List[Client_Thread_List.length-1].start();

                //manda ai client il numero di genti connesse
                Send_To_All_Clients(Client_Handler_Class_List, Integer.toString(Client_Handler_Class_List.length));
                
            }



            Send_To_All_Clients(Client_Handler_Class_List, Client_Handler_Class_List[0].Exit_Lobby_Msg);
            
            
            //FASE 2: CORPO PRINCIPALE DEL GIOCO (ci abbiamo messo troppo tempo per arrivare qui)
            //Ci devono essere solo 6 domande
            System.out.println("[Getting into Phase 2]");

            String Chosen_Letter = Character.toString((char)(Random_Generator.nextInt('z' - 'a') + 'a'));
            String[] Client_Questions = new String[6];
            String[][] Client_Answers = new String[Client_Handler_Class_List.length][6];

            //mando la lettera
            System.out.println("lettera: " + Chosen_Letter);
            Send_To_All_Clients(Client_Handler_Class_List, Chosen_Letter);
            //magari settiamo le domande prima di mandarle
            Client_Questions[0] = "Nomi";
            Client_Questions[1] = "Cose";
            Client_Questions[2] = "Citta";
            Client_Questions[3] = "Animali";
            Client_Questions[4] = "Lavori";
            Client_Questions[5] = "Persone famose";
            //mandiamo le domande

            for(int i = 0; i < Client_Questions.length; i++){
                Send_To_All_Clients(Client_Handler_Class_List, Integer.toString(i) + Client_Questions[i]);
            }

            boolean A_Client_Answered = false;
            boolean Always_True = true;
            //il server aspetta che un client abbia risposto
            while(Always_True){
                if(A_Client_Answered){
                    System.out.println("A client answered");
                    TimeUnit.SECONDS.sleep(10);
                    for(int i = 0; i < Client_Handler_Class_List.length; i++){
                        Received_String = Client_Handler_Class_List[i].Get_Input();
                        if(Received_String != null && !Received_String.equals("")){
                            Client_Answers[i] = Received_String.split(Client_Handler_Class_List[0].New_Line_Divider_Symbol);
                        }
                    }
                    break;
                }
                else{
                    for(int i = 0; i < Client_Handler_Class_List.length; i++){
                        Received_String = Client_Handler_Class_List[i].Get_Input();
                        if(Received_String != null && !Received_String.equals("")){
                            System.out.println("Client " + i + " says " + Received_String);
                            Client_Answers[i] = Received_String.split(Client_Handler_Class_List[0].New_Line_Divider_Symbol);
                            A_Client_Answered = true;
                            Send_To_All_Clients(Client_Handler_Class_List, Client_Handler_Class_List[0].A_Client_Answered_Msg);
                        }
                    }
                }
            }
            //un client ha risposto, tutti gli altri hanno 10 secondi per rispondere
            
            
            Send_To_All_Clients(Client_Handler_Class_List, Client_Handler_Class_List[0].Show_Client_Answers_Msg);
            
            //adesso abbiamo tutte le risposte, mando le risposte di tutti i client a tutti, prima creo la stringa che le contiene
            //la stringa in questione è formata da tutte le risposte dei client messi l'una dopo l'altra preceduti dal numero di domanda a cui rispondono, quindi sarà 0risposta~1risposta~2risposta.........~0risposta~1risposta e cosi via
            String All_Answers = "";
            for(int i = 0; i < Client_Handler_Class_List.length; i++){
                for(int j = 0; j < Client_Answers[0].length; j++){
                    All_Answers = All_Answers + Client_Handler_Class_List[0].New_Line_Divider_Symbol + j + Client_Answers[i][j];
                }
            }
            All_Answers = All_Answers.replaceFirst(Client_Handler_Class_List[0].New_Line_Divider_Symbol, "");

            System.out.println(All_Answers);
            Send_To_All_Clients(Client_Handler_Class_List,All_Answers);
            


/* 
            A_Client_Answered = false;
            while(!A_Client_Answered){
                if(){
                    TimeUnit.SECONDS.sleep(10);

                    break;
                }
                else{

                }
            }
*/            
            
            
//                for(int i = 0; i < Client_Handler_Class_List.length; i++){for(int j = 0; j < Client_Answers[i].length; j++){System.out.println("Client " + i + " answered " + Client_Answers[i][j] + " to question " + j);}}
            while (true) {
            }



        }

        catch (InterruptedException e){
            throw new RuntimeException(e);
        }
        catch (IOException e){
            throw new RuntimeException(e);
        }
    }
}