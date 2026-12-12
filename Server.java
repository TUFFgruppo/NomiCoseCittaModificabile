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
                    TimeUnit.SECONDS.sleep(20);
                    for(int i = 0; i < Client_Handler_Class_List.length; i++){
                        Received_String = Client_Handler_Class_List[i].Get_Input();
                        if(Received_String != null && !Received_String.equals("")){
                            //in Client_Answers la i è il numero del client e la j è la risposta ad una certa domanda, nell'ordine in cui vengono poste, quindi i=0 j=0 sarà la risposta del primo client alla prima domanda
                            Client_Answers[i] = Received_String.split(Client_Handler_Class_List[0].New_Line_Divider_Symbol);
                        }
                        else{
                            for (int j = 0; j < Client_Answers[i].length; j++) {
                                Client_Answers[i][j] = "Non ha risposto";
                            }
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
            //un client ha risposto, tutti gli altri hanno 20 secondi per rispondere
            
            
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
            


            //Raccogli le votazioni dei client

            A_Client_Answered = false;
            //Questo array ha la stessa struttura di Client Answers a riga 135 circa, dove la i indica il numero del client a cui appartiene la risposta giudicata e la j indica quale delle sue risposte stiamo giudicando, il contenuto di Client_Judgments[i][j] è un numero che indica quanti client hanno votato a favore di quella risposta
            int[][] Client_Judgments = new int[Client_Handler_Class_List.length][6];
            for(int i = 0; i < Client_Handler_Class_List.length; i++){
                for(int j = 0; j < Client_Judgments[0].length; j++){
                    Client_Judgments[i][j] = 0;
                }
            }

            String[] Temporary_Buffer = new String[6];

            //indica se ho gia ottenuto il giudizio di quel client
            boolean[] Already_Know_Judgment = new boolean[Client_Handler_Class_List.length];

            for(int i = 0; i < Client_Handler_Class_List.length; i++){
                for(int j = 0; j < Client_Judgments[0].length; j++){
                    Already_Know_Judgment[i] = false;
                }
            }

            boolean All_Clients_Judged = false;
            boolean Bad_input = false;
            while(!All_Clients_Judged){
                for(int i = 0; i < Client_Handler_Class_List.length; i++){
                    Received_String = Client_Handler_Class_List[i].Get_Input();

                    if(Received_String != null && !Received_String.equals("") && !Already_Know_Judgment[i]){
                        //qui dentro contengo i giudizi di un client, in forma N.client_giudicato + N.domanda + giudizio, quindi tipo 010, che per esempio significa "non accetto la risposta alla domanda 1 del client 0"
                        System.out.println("ho ricevuto " + Received_String);
                        Received_String = Received_String.replaceAll("null", "1");
                        Temporary_Buffer = Received_String.split(Client_Handler_Class_List[i].New_Line_Divider_Symbol);

                        //controllo se abbiamo ottenuto solo numeri e non lettere
                        Bad_input = false;
                        for(int j = 0; j < Temporary_Buffer[0].length(); j++){
                            if(!Character.isDigit(Temporary_Buffer[0].toCharArray()[j])){
                                Bad_input = true;
                                break;
                            }
                        }
                        //indica il numero di caratteri che deve contenere la stringa con le risposte, ovvero 24*num di client -1, perchè 24 è il numero di caratteri necessari per la risposta di un client + le tilde e il -1 serve per eliminare la prima tilde
                        if(Received_String.length() != 24*Client_Handler_Class_List.length-1){
                            Bad_input = true;
                        }

                        if(!Bad_input){
                            for(int j = 0; j < Temporary_Buffer.length; j++){
                                //zio pera questa stringa di codice è letteralmente la torre di babele, in ogni caso quello che fa è che a partire dal contenuto di temporary_buffer[j] (leggi il commento un po piu in alto per piu informazioni a riguardo), fa la somma dei giudizi quindi se 2 client votano a favore della risposta j del client i allora Client_Judgments[i][j] = 2
                                Client_Judgments[Integer.parseInt(Character.toString(Temporary_Buffer[j].charAt(0)))][Integer.parseInt(Character.toString(Temporary_Buffer[j].charAt(1)))] += Integer.parseInt(Character.toString(Temporary_Buffer[j].charAt(2)));
                            }
                            Already_Know_Judgment[i] = true;
                        }
                    }
                }

                //controllo se gia conosco i giudizi di tutti
                All_Clients_Judged = true;
                for(int i = 0; i < Already_Know_Judgment.length; i++){
                    if(!Already_Know_Judgment[i]){
                        All_Clients_Judged = false;
                        break;
                    }
                }

            }

            Send_To_All_Clients(Client_Handler_Class_List, Client_Handler_Class_List[0].All_Clients_Judged_Msg);
            
            //abbiamo i giudizi di tutti, decido chi ha vinto

            int[] Client_Points = new int[Client_Handler_Class_List.length];

            for (int i = 0; i < Client_Points.length; i++) {
                Client_Points[i] = 0;
            }
            
            //una risposta è considerata valida se metà dei client la considerano valida, arrotondando per eccesso (quindi in un game da 3 client almeno 2 devono considerarla giusta)
            //se abbiamo un numero di client dispari allora aggiungi 1 al numero di voti minimi (perche java arrotonda per difetto)
            int Minimum_Positive_Judgements = 0;
            if(Client_Handler_Class_List.length % 2 == 0){
                Minimum_Positive_Judgements = Client_Handler_Class_List.length/2;
            }
            else{
                Minimum_Positive_Judgements = Client_Handler_Class_List.length/2 + 1;
            }

            System.out.println("Minimum Positive Judgements " + Minimum_Positive_Judgements);

            for(int i = 0; i < Client_Handler_Class_List.length; i++){
                for (int j = 0; j < Client_Answers[0].length; j++){
                    if(Client_Judgments[i][j] >= Minimum_Positive_Judgements){
                        Client_Points[i] += 1;
                    }
                }
            }

            
            //sappiamo chi ha fatto il numero maggiore di punti, mando la classifica
            String Leaderboard = "";
            int Current_Winner = 0;
            
            System.out.println(Client_Points[0]);
            System.out.println(Client_Points[1]);

            for(int i = 0; i < Client_Handler_Class_List.length; i++) {
                if(Client_Points[i] < Client_Points[Current_Winner]){
                    Current_Winner = i;
                }
            }
            
            Leaderboard = Integer.toString(Current_Winner);

            for (int i = 0; i < Client_Handler_Class_List.length; i++) {
                if(Client_Points[i] == Client_Points[Current_Winner] && i != Current_Winner){
                    Leaderboard = Leaderboard + Client_Handler_Class_List[0].New_Line_Divider_Symbol + Integer.toString(i);
                }
            }



/*
            for(int i = 0; i < Client_Points.length; i++) {
                for(int j = 0; j < Client_Points.length; j++) {
                    if(!Leaderboard.contains(Integer.toString(Current_Winner)) && Client_Points[j] > Client_Points[Current_Winner]){
                        Current_Winner = j;
                    }
                    Leaderboard = Leaderboard + Client_Handler_Class_List[0].New_Line_Divider_Symbol + Current_Winner;
                }
            }
            Leaderboard = Leaderboard.replaceFirst(Client_Handler_Class_List[0].New_Line_Divider_Symbol, "");
*/
            System.out.println("La classifica è " + Leaderboard);

            
            
            while (true) {
                Send_To_All_Clients(Client_Handler_Class_List, Leaderboard);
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