
import Util.Scheduler;

import java.util.ArrayList;
import java.util.Arrays;


public class Main {
    public static void main(String[] args) {

        Scheduler schedule = new Scheduler(true,true,true,true,true);
//        schedule.FCFS();
//        schedule.RR(5);
//        schedule.MLQ(5, 10);
//        schedule.SJF();
        schedule.PrioritySheduling();

        int numQueue = 3;
        int fcfsTQ = Integer.MAX_VALUE;
        ArrayList<Integer> queueTimeQuantum = new ArrayList<>(Arrays.asList(5,10,fcfsTQ));
        //schedule.MLFQ(numQueue, queueTimeQuantum);

    }
}
