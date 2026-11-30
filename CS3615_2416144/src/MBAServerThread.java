import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class MBAServerThread extends Thread {
	
	  private Socket mbaSocket = null;
	  private SharedMBAState mySharedStateObject;
	  private String myServerThreadName;
	  private double mySharedVariable;
	   
	  //Setup the thread
	  	public MBAServerThread(Socket mbaSocket, String MBAServerThreadName, SharedMBAState SharedObject) {
		
//		  super(ActionServerThreadName);
		  this.mbaSocket = mbaSocket;
		  mySharedStateObject = SharedObject;
		  myServerThreadName = MBAServerThreadName;
		}

	  public void run() {
	    try {
	      System.out.println(myServerThreadName + "initialising.");
	      PrintWriter out = new PrintWriter(mbaSocket.getOutputStream(), true);
	      BufferedReader in = new BufferedReader(new InputStreamReader(mbaSocket.getInputStream()));
	      String inputLine, outputLine;

	      while ((inputLine = in.readLine()) != null) {
	    	  // Get a lock first
	    	  try { 
	    		  mySharedStateObject.acquireLock();  
	    		  outputLine = mySharedStateObject.processInput(myServerThreadName, inputLine);
	    		  out.println(outputLine);
	    		  mySharedStateObject.releaseLock();  
	    	  } 
	    	  catch(InterruptedException e) {
	    		  System.err.println("Failed to get lock when reading:"+e);
	    	  }
	      }

	       out.close();
	       in.close();
	       mbaSocket.close();

	    } catch (IOException e) {
	      e.printStackTrace();
	    }
	  }

}
