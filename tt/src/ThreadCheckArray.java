import java.util.ArrayList;

public class ThreadCheckArray implements Runnable 
{
	private boolean flag;
	private boolean [] winArray;
	SharedData sd;
    ArrayList<Integer> array;
	int b;
	
	public ThreadCheckArray(SharedData sd) 
	{
		this.sd = sd;	
		synchronized (sd) 
		{
			array = sd.getArray();
			b = sd.getB();
		}		
		winArray = new boolean[array.size()];
	}
	
	void rec(int n, int b)
	{
	    synchronized (sd) 
	    {
	        if (sd.getFlag())
	            return;
	    }

	    if (n < 0)
	    {
	        if (b == 0)
	            flag = true;
	        return;
	    }

	    int current = array.get(n);

	    rec(n-1, b - current);
	    if (flag)
	        winArray[n] = true;

	    synchronized (sd) 
	    {
	        if (sd.getFlag())
	            return;
	    }

	    rec(n-1, b);
	}

	public void run() {
		if (array.size() != 1)
			if (Thread.currentThread().getName().equals("thread1"))
				rec(array.size()-1, b - array.getLast());
			else 
				rec(array.size()-1, b);
		if (array.size() == 1)
			if (b == array.getFirst() && !flag)
			{
				winArray[0] = true;
				flag = true;
			}
		if (flag)
		{
			if (Thread.currentThread().getName().equals("thread1"))
				winArray[array.size() - 1] = true;
			synchronized (sd) 
			{
			    if (!sd.getFlag())
			    {
			        sd.setWinArray(winArray);
			        sd.setFlag(true);   // 👈 هذا اللي ناقص عندك
			    }
			}
		}
	}
}
