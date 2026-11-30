
public class SharedMBAState {
	
	private SharedMBAState mySharedObj;
	private String myThreadName;
	private double moneyA;
	private double moneyB;
	private double moneyC;
	private boolean unlockedA = false;
	private boolean askingAddA = false;
	private boolean askingSubA = false;
	private boolean askingTransferA = false;
	private boolean askingTranNumA = false;
	private String otherAccountA = "";
	private boolean unlockedB = false;
	private boolean askingAddB = false;
	private boolean askingSubB = false;
	private boolean askingTransferB = false;
	private boolean askingTranNumB = false;
	private String otherAccountB = "";
	private boolean unlockedC = false;
	private boolean askingAddC = false;
	private boolean askingSubC = false;
	private boolean askingTransferC = false;
	private boolean askingTranNumC = false;
	private String otherAccountC = "";
	private boolean accessing=false; // true a thread has a lock, false otherwise
	private int threadsWaiting=0; // number of waiting writers

// Constructor	
	
	SharedMBAState(double StartValue) {
		moneyA = StartValue;
		moneyB = StartValue;
		moneyC = StartValue;
	}

//Attempt to aquire a lock
	
	  public synchronized void acquireLock() throws InterruptedException{
	        Thread me = Thread.currentThread(); // get a ref to the current thread
	        System.out.println(me.getName()+" is attempting to acquire a lock!");	
	        ++threadsWaiting;
		    while (accessing) {  // while someone else is accessing or threadsWaiting > 0
		      System.out.println(me.getName()+" waiting to get a lock as someone else is accessing...");
		      //wait for the lock to be released - see releaseLock() below
		      wait();
		    }
		    // nobody has got a lock so get one
		    --threadsWaiting;
		    accessing = true;
		    System.out.println(me.getName()+" got a lock!"); 
		  }

		  // Releases a lock to when a thread is finished
		  
		  public synchronized void releaseLock() {
			  //release the lock and tell everyone
		      accessing = false;
		      notifyAll();
		      Thread me = Thread.currentThread(); // get a ref to the current thread
		      System.out.println(me.getName()+" released a lock!");
		  }
		  
		  //Add method
		  
		  
		  public void Add_money(String account, double value) {
			  if(account.equals("A")) {
				  moneyA += value;
			  }
			  else if(account.equals("B")) {
				  moneyB += value;
			  }
			  else if(account.equals("C")) {
				  moneyC += value;
			  }
		  }
		  
		  public void Subtract_money(String account, double value) {
			  if(account.equals("A")) {
				  moneyA -= value;
			  }
			  else if(account.equals("B")) {
				  moneyB -= value;
			  }
			  else if(account.equals("C")) {
				  moneyC -= value;
			  }
		  }
		  
		  public void Transfer_money(String account1, String account2, double value) {
			  if(account1.equals("A") && account2.equals("B")) {
				  moneyA -= value;
				  moneyB += value;
			  }
			  else if(account1.equals("B") && account2.equals("A")) {
				  moneyB -= value;
				  moneyA += value;
			  }
			  else if(account1.equals("A") && account2.equals("C")) {
				  moneyA -= value;
				  moneyC += value;
			  }
			  else if(account1.equals("C") && account2.equals("A")) {
				  moneyC -= value;
				  moneyA += value;
			  }
			  else if(account1.equals("B") && account2.equals("C")) {
				  moneyB -= value;
				  moneyC += value;
			  }
			  else if(account1.equals("C") && account2.equals("B")) {
				  moneyC -= value;
				  moneyB += value;
			  }
			  System.out.println("After transfer -> A: " + moneyA + ", B: " + moneyB + ", C: " + moneyC);
		  }
	
	
    /* The processInput method */

	public synchronized String processInput(String myThreadName, String theInput) {
    		System.out.println(myThreadName + " received "+ theInput);
    		String theOutput = null;
    		// Check what the client said
    		if (myThreadName.equals("ServerThread_A")) {
    	        if (theInput.equalsIgnoreCase("Unlock")) {
    	            unlockedA = true;
    	            theOutput = "Unlocked! Type Add, Subtract or Transfer";
    	        } else if (unlockedA && theInput.equalsIgnoreCase("Add")) {
    	            askingAddA = true;
    	            theOutput = "How much?";
    	        } else if (unlockedA && askingAddA) {
    	            double value = Double.parseDouble(theInput.trim());
    	            Add_money("A", value);
    	            askingAddA = false;
    	            unlockedA = false;
    	            theOutput = "Added " + value + " to A. Total: " + moneyA;
    	        }else if (unlockedA && theInput.equalsIgnoreCase("Subtract")) {
    	            askingSubA = true;
    	            theOutput = "How much?";
    	        } else if (unlockedA && askingSubA) {
    	            double value = Double.parseDouble(theInput.trim());
    	            Subtract_money("A", value);
    	            askingSubA = false;
    	            unlockedA = false;
    	            theOutput = "Subtracted " + value + " to A. Total: " + moneyA;
    	        }else if (unlockedA && theInput.equalsIgnoreCase("Transfer")) {
    	            askingTransferA = true;
    	            theOutput = "To who? (B or C)";
    	        } else if (unlockedA && askingTransferA) {
    	            otherAccountA = theInput.trim().toUpperCase();
    	            askingTransferA = false;
    	            askingTranNumA = true;
    	            theOutput = "How much?";
    	        } else if (unlockedA && askingTranNumA) {
    	        	double value = Double.parseDouble(theInput.trim());
    	        	Transfer_money("A", otherAccountA, value);
    	        	askingTranNumA = false;
    	            unlockedA = false;
    	            theOutput = "Transferred " + value + " from A to " + otherAccountA + " (done).";
    	            otherAccountA = "";
    	            
    	        }else {
    	            theOutput = "Send Unlock first";
    	        }
    	    }
    		if (myThreadName.equals("ServerThread_B")) {
    	        if (theInput.equalsIgnoreCase("Unlock")) {
    	            unlockedB = true;
    	            theOutput = "Unlocked! Type Add, Subtract or Transfer";
    	        } else if (unlockedB && theInput.equalsIgnoreCase("Add")) {
    	            askingAddB = true;
    	            theOutput = "How much?";
    	        } else if (unlockedB && askingAddB) {
    	            double value = Double.parseDouble(theInput.trim());
    	            Add_money("B", value);
    	            askingAddB = false;
    	            unlockedB = false;
    	            theOutput = "Added " + value + " to B. Total: " + moneyB;
    	        }else if (unlockedB && theInput.equalsIgnoreCase("Subtract")) {
    	            askingSubB = true;
    	            theOutput = "How much?";
    	        } else if (unlockedB && askingSubB) {
    	            double value = Double.parseDouble(theInput.trim());
    	            Subtract_money("B", value);
    	            askingSubB = false;
    	            unlockedB = false;
    	            theOutput = "Subtracted " + value + " to B. Total: " + moneyB;
    	        }else if (unlockedB && theInput.equalsIgnoreCase("Transfer")) {
    	            askingTransferB = true;
    	            theOutput = "To who? (A or C)";
    	        } else if (unlockedB && askingTransferB) {
    	            otherAccountB = theInput.trim().toUpperCase();
    	            askingTransferB = false;
    	            askingTranNumB = true;
    	            theOutput = "How much?";
    	        } else if (unlockedB && askingTranNumB) {
    	        	double value = Double.parseDouble(theInput.trim());
    	        	Transfer_money("B", otherAccountB, value);
    	        	askingTranNumB = false;
    	            unlockedB = false;
    	            theOutput = "Transferred " + value + " from B to " + otherAccountB + " (done).";
    	            otherAccountB = "";
    	            
    	        }else {
    	            theOutput = "Send Unlock first";
    	        }
    	    }
    		if (myThreadName.equals("ServerThread_C")) {
    	        if (theInput.equalsIgnoreCase("Unlock")) {
    	            unlockedC = true;
    	            theOutput = "Unlocked! Type Add, Subtract or Transfer";
    	        } else if (unlockedC && theInput.equalsIgnoreCase("Add")) {
    	            askingAddC = true;
    	            theOutput = "How much?";
    	        } else if (unlockedC && askingAddC) {
    	            double value = Double.parseDouble(theInput.trim());
    	            Add_money("C", value);
    	            askingAddC = false;
    	            unlockedC = false;
    	            theOutput = "Added " + value + " to C. Total: " + moneyC;
    	        }else if (unlockedC && theInput.equalsIgnoreCase("Subtract")) {
    	            askingSubC = true;
    	            theOutput = "How much?";
    	        } else if (unlockedC && askingSubC) {
    	            double value = Double.parseDouble(theInput.trim());
    	            Subtract_money("C", value);
    	            askingSubC = false;
    	            unlockedC = false;
    	            theOutput = "Subtracted " + value + " to C. Total: " + moneyC;
    	        }else if (unlockedC && theInput.equalsIgnoreCase("Transfer")) {
    	            askingTransferC = true;
    	            theOutput = "To who? (A or B)";
    	        } else if (unlockedC && askingTransferC) {
    	            otherAccountC = theInput.trim().toUpperCase();
    	            askingTransferC = false;
    	            askingTranNumC = true;
    	            theOutput = "How much?";
    	        } else if (unlockedC && askingTranNumC) {
    	        	double value = Double.parseDouble(theInput.trim());
    	        	Transfer_money("C", otherAccountC, value);
    	        	askingTranNumC = false;
    	            unlockedC = false;
    	            theOutput = "Transferred " + value + " from C to " + otherAccountC + " (done).";
    	            otherAccountC = "";
    	            
    	        }else {
    	            theOutput = "Send Unlock first";
    	        }
    	    }
 
     		//Return the output message to the ActionServer
    		System.out.println(theOutput);
    		return theOutput;
    	}	

}
