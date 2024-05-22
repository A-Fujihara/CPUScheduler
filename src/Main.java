
import Util.Scheduler;


public class Main {
    public static void main(String[] args) {

        Scheduler schedule = new Scheduler(true,true,true,true,true);
//        schedule.FCFS();
//        schedule.RR(5);
//        schedule.MLQ(5, 10);
        schedule.SJF();

    }
}
