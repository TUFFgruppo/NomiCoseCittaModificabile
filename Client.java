import Thread_Functions.Client_handler;
import java.io.*;
import java.net.*;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;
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
            //questo "elimina" il \n rimanente da input.nextint
            Input.nextLine();
            System.out.println("inserisci l'ip del pc");
            String ServerIp = Input.nextLine();
            final InetSocketAddress SERVERADDRESS = new InetSocketAddress(ServerIp, ServerPort);
            
            ClientSock.connect(SERVERADDRESS);
            
            //IMPORTANTE: PrintWriter manda dati solo se fai flush, aggiungi true come secondo parametro per l'auto flush

            Client_handler Server_Handler_Class = new Client_handler(ClientSock);
            Thread Server_Handler_Thread = new Thread(Server_Handler_Class);
            Server_Handler_Thread.start();

            //FASE 1: Lobby
            String Received_String = "";
            String To_send = "";
            int Current_Player_Count;

            //IMPORTANTE AVVERTENZA BESTEMMIE VOLANTI NON PUOI DIRE String1 == String2 DEVI DIRE String1.equals(String2)
            while(!Received_String.equals(Server_Handler_Class.Exit_Lobby_Msg)){
                Received_String = Server_Handler_Class.Get_Input();
                
                if(Received_String.equals(Server_Handler_Class.First_Client_Joined_Msg) && To_send.equals("")){
                    System.out.println("Sei il primo client ad essere entrato, quante persone giocheranno oggi?");
                    To_send = Input.nextLine();

                    //controllo se ha messo una lettera e non un numero
                    for(int i = 0; i < To_send.length(); i++){
                        if(Character.isDigit(To_send.toCharArray()[i]) == false){
                            System.out.println("hai messo come numero una stringa idiota");
                            To_send = "";
                            break;
                        }
                        if(i == To_send.length()-1){Server_Handler_Class.Send(To_send);}
                    }

                }
                if(!Received_String.equals("") && Character.isDigit(Received_String.toCharArray()[0])){Current_Player_Count = Integer.parseInt(Received_String); System.out.println("Current players connected: " + Current_Player_Count);}
                


            }
            System.out.println("getting out of lobby");
            //FASE 2: CORPO PRINCIPALE DEL GIOCO (ci abbiamo messo sin troppo tempo per arrivare qui)
            //ci devono essere solo 6 domande
            
            String Chosen_Letter = "";
            String[] Questions = new String[6];
            String[] Answers = new String[6];
            String[] All_Client_Answers = new String[6];
            boolean All_Questions_Received = false;

            while (!All_Questions_Received || Chosen_Letter.equals("")) {
                
                Received_String = Server_Handler_Class.Get_Input();
                //se la stringa ricevuta inizia con una lettera è la lettera iniziale della parola
                
                if(!Received_String.equals("") && Character.isLetter(Received_String.toCharArray()[0])){
                    Chosen_Letter = Received_String;
                    System.out.println("la lettera scelta è " + "\"" + Chosen_Letter + "\"");
                }
                
                //se la stringa ricevuta inizia con un numero allora è una domanda, e il numero indica il numero della domanda dove lo 0 è la prima
                
                
                if(!Received_String.equals("") && Character.isDigit(Received_String.toCharArray()[0])){
                    //so che è molto lungo ma quello che dovrebbe fare è che mette nello slot corretto di Questions[] la domanda
                    Questions[Integer.parseInt(Character.toString(Received_String.toCharArray()[0]))] = Received_String.replaceFirst(Character.toString(Received_String.toCharArray()[0]), "");
                    //controllo se abbiamo ricevuto tutto
                    All_Questions_Received = true;
                    for(int i = 0; i < Questions.length; i++){
                        //NON togliete questa cosa altrimenti l'ultima domanda non viene ricevuta bene, è tipo la foto della noce di cocco in tf2 che se la elimini il programma esplode per nessuna ragione
                        TimeUnit.MILLISECONDS.sleep(10);
                        if(Questions[i] == null || Questions[i].equals("")){
                            //non abbiamo tutte le domande
                            All_Questions_Received = false;
                            break;
                        }
                    }
                }
            }
            
            for(int i = 0; i < Questions.length; i++){System.out.println(Questions[i]);}
            //NON eliminare questa cosa è necessaria
            Server_Handler_Class.Send("");
            //ora che abbiamo tutte le domande facciamo la parte a cui si risponde
            //setto a un array vuoto tutte le risposte
            for(int i = 0; i < Answers.length; i++){Answers[i] = "";}

            for(int i = 0; i < Answers.length; i++){
                //rispondi alle domande
                if(Answers[i] == null || Answers[i].equals("")){
                    Received_String = Server_Handler_Class.Get_Input();
                    if(Received_String.equals(Server_Handler_Class.A_Client_Answered_Msg)){
                        System.out.println("Hai 20 secondi per finire le tue risposte");
                    }
                    System.out.println("Domanda " + i + ": " + Questions[i]);
                    Answers[i] = Input.nextLine();
                }
            }

            //ora che tutte le domande hanno risposta, le manderemo al server, questi commenti iniziano a sembrarmi una ricetta di cucina
            String Answers_String = "";
            //gli mando una stringa singola con tutte le risposte, divise da un tilde
            for(int i = 0; i < Answers.length; i++){
                Answers_String = Answers_String + Server_Handler_Class.New_Line_Divider_Symbol + Answers[i];
            }
            Answers_String = Answers_String.replaceFirst(Server_Handler_Class.New_Line_Divider_Symbol, "");
            System.out.println("Le tue risposte sono state mandate");

            while(!Received_String.equals(Server_Handler_Class.Show_Client_Answers_Msg)){
                Received_String = Server_Handler_Class.Get_Input();
                Server_Handler_Class.Send(Answers_String);
            }
            


            //riciclo Answers per metterci dentro le risposte di tutti i client
            //in questo array il primo indice indica la domanda a cui si deve rispondere e il secondo le risposte
            List<String>[] Answers_Divided_By_Question = new List[6];
            
            for(int i = 0; i < Answers_Divided_By_Question.length; i++){
                Answers_Divided_By_Question[i] = new ArrayList<>();
            }
            
            boolean Already_Received = false;
            boolean Already_Answered = false;
            To_send = "";
            while(!Received_String.equals(Server_Handler_Class.All_Clients_Judged_Msg)){
                TimeUnit.MILLISECONDS.sleep(10);
                Received_String = Server_Handler_Class.Get_Input();
                
                //ricevo le risposte
                //se la stringa non è vuota e non inizia come i messaggi predefiniti e non abbiamo gia ottenuto i dati
                if(!Received_String.equals("") && Received_String != null && !Character.toString(Received_String.toCharArray()[0]).equals("[") && !Already_Received){
                    System.out.println(Received_String);
                    Answers = Received_String.split(Server_Handler_Class.New_Line_Divider_Symbol);
                    //i è il numero di domanda, quindi per ogni domanda
                    for(int i = 0; i < Questions.length; i++){
                        //j è l'lindice della risposta che stiamo controllando, quindi controlla ogni risposta, ergo Answers.lengt indica il numero di client*6
                        for(int j = 0; j < Answers.length; j++){
                            //in questo if trovo le risposte che rispondono ad una certa domanda
                            if(Answers[j].startsWith(Integer.toString(i))){
                                //metti nello slot i (domanda) tutte le risposte (j) che hanno come inizio il numero giusto di domanda i senza il numero
                                Answers_Divided_By_Question[i].add(Answers[j].replaceFirst(Integer.toString(i), ""));
                            }
                        }
                        
                    }
                    Already_Received = true;
                }
                

                //rispondo alle domande
                //se ho gia ricevuto allora dimmi quali ti sembrano corrette e quali no
                if(Already_Received && !Already_Answered){
                    String[][] Accept_Answers_List = new String[6][Answers_Divided_By_Question[0].size()];
                    //di default tutte le risposte sono corrette

                    for(int i = 0; i < Answers_Divided_By_Question.length; i++){
                        for(int j = 0; j < Answers_Divided_By_Question[i].size(); j++){
                            Accept_Answers_List[i][j] = "1";
                        }
                    }

                    System.out.println("Dimmi se accettare le risposte (usa solo 0/1)");
                    for(int i = 0; i < Answers_Divided_By_Question.length; i++){
                        System.out.println("Domanda " + i + ":" + Questions[i]);
                        for(int j = 0; j < Answers_Divided_By_Question[i].size(); j++){
                            System.out.println("Risposta del client " + j + ": " + Answers_Divided_By_Question[i].get(j));
                            //questa lista contiene una serie di zeri e uni se lo user non è un idiota, dove 1 è accettato e 0 è non accettato
                            Accept_Answers_List[i][j] =  Input.nextLine();
                        }
                    }

                    //adesso che abbiamo tutti i giudizi creo la stringa da mandare che contiene tutti i giudizi
                    for(int i = 0; i < Questions.length; i++){
                        for(int j = 0; j < Accept_Answers_List[0].length; j++){
                            //qui la i indica il numero della domanda e la j indica il numero del client che ha risposto a quella domanda
                            //la stringa to send sarà tilde + N.client + N.domanda + giudizio
                            To_send = To_send + Server_Handler_Class.New_Line_Divider_Symbol + j + i + Accept_Answers_List[i][j];
                        }
                    }
                    To_send = To_send.replaceFirst(Server_Handler_Class.New_Line_Divider_Symbol, "");
                    System.out.println(To_send);
                    
                    Already_Answered = true;
                }
                if(!To_send.equals("")){
                    Server_Handler_Class.Send(To_send);
                }
            }
            
            //la leaderboard è lunga quanto il numero di client
            String[] Leaderboard = new String[Answers_Divided_By_Question[0].size()];
            while(true) {
                Received_String = Server_Handler_Class.Get_Input();
                Leaderboard = Received_String.split(Server_Handler_Class.New_Line_Divider_Symbol);
                System.out.println("il/i vincitori sono client " +  Received_String.replaceAll(Server_Handler_Class.New_Line_Divider_Symbol, " e "));
            }


        } catch (InterruptedException e){
            throw new RuntimeException(e);
        }
        catch (IOException e){
            throw new RuntimeException(e);
        }
    }
}