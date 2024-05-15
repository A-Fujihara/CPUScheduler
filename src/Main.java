package src;


import src.Algorithm.Algorithm;
import src.Algorithm.FCFS;
import src.Algorithm.RoundRobin;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        Scheduler schedule = new Scheduler(true,true,true,true,true);
        schedule.FCFS();
        schedule.RR(5);


    }
}
