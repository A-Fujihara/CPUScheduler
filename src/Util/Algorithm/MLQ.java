package Util.Algorithm;

import Util.Process;
import Util.ProcessModule;
import Util.Statistics;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class MLQ implements Algorithm {
    private final Queue<ProcessModule> readyQ1; // Queue 1 (highest priority)
    private final Queue<ProcessModule> readyQ2; // Queue 2 (medium priority)
    private final Queue<ProcessModule> readyQ3; // Queue 3 (lowest priority)
    private final Queue<ProcessModule> ioQ;
    private final Queue<Process> processes;
    private final ArrayList<String> completedProcesses;
    private final List<Statistics> stats;
    private int currentTime;
    private final int quantum1;
    private final int quantum2;
    private double idleTime;
    private final boolean printCurrenTime;
    private final boolean printCurrentProcess;
    private final boolean printReadyQueue;
    private final boolean printIoProcess;
    private final boolean printCompleted;

    public MLQ(List<Process> processes, int quantum1, int quantum2, boolean currentExecutionTime, boolean runningProcess,
               boolean readQueue, boolean ioProcess, boolean completed) {
        this.readyQ1 = new ArrayDeque<>();
        this.readyQ2 = new ArrayDeque<>();
        this.readyQ3 = new ArrayDeque<>();
        this.ioQ = new ArrayDeque<>();
        this.processes = new ArrayDeque<>();
        this.stats = new ArrayList<>();
        this.completedProcesses = new ArrayList<>();
        this.currentTime = 0;
        this.quantum1 = quantum1;
        this.quantum2 = quantum2;
        this.idleTime = 0;
        this.printCurrenTime = currentExecutionTime;
        this.printCurrentProcess = runningProcess;
        this.printReadyQueue = readQueue;
        this.printIoProcess = ioProcess;
        this.printCompleted = completed;

        for (Process process : processes) {
            this.processes.add(process);
            this.stats.add(new Statistics(process.getProcessID()));
        }
    }

    @Override
    public void algorithm() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/output/MLQ.txt"))) {
            while (!this.processes.isEmpty()) {
                addProcessToQueue();
                checkEmptyProcess();
                if (readyQ1.isEmpty() && readyQ2.isEmpty() && readyQ3.isEmpty()) {
                    writer.write(printProcess());
                }
                removeProcessFromIoQ();
                // we need to run all the processes in the first readyQ, then we can change to
                //    readyQ2. readyQ2 will have all the downgraded processes that got interrupted
                //    by the quantum time running out. then the same thing with switching to readyQ3
                //    when the next quantum downgrades all the processes or then run complete. then its FCFS.

                // Process Queue 1 (highest priority)
                processQueue(readyQ1, quantum1, 1);

                // Process Queue 2 (medium priority)
                processQueue(readyQ2, quantum2, 2);

                // Process Queue 3 (lowest priority) - FCFS
                processQueueFCFS(readyQ3);
            }
            writer.write(printCompleted());
            writer.write(getStatistic());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //FIXME need to be able to add to readyQ1 when needed, then also the other queues
    //FIXMe      when appropriate.
    @Override
    public void addProcessToQueue() {
        for (Process process : processes) {
            if (!process.isEmptyProcessModule()) {
                if (!isInIoQueue(process.getProcessID()) && !process.isIoModule()) {
                    ProcessModule current = process.addModule();
                    stats.get(current.getProcessIndex()).addTotalBurstTime(current.getBurstTime());
                    readyQ1.add(current); // Add to highest priority queue initially
                } else if (!isInReadyQueue(process.getProcessID(),readyQ1) && process.isIoModule()) {
                    ProcessModule current = process.addModule();
                    stats.get(current.getProcessIndex()).addTotalBurstTime(current.getBurstTime());
                    current.setInitiatedTime(currentTime);
                    ioQ.add(current); // I/O queue not used in this implementation
                }
            }
        }
    }

    private void processQueue(Queue<ProcessModule> queue, int quantum, int queueLevel) {
        // clone the queue as we might alter it during iteration
        Queue<ProcessModule> clonedQueue = new LinkedList<>(queue);
        for (ProcessModule current : clonedQueue) {
            int remainingBurstTime = current.getBurstTime();

            // If process isn't finished within time quantum
            if (remainingBurstTime > quantum) {
                // Process for the duration of quantum
                for (int q = quantum; q > 0; q--) {
                    stats.get(current.getProcessIndex()).setRespondTime(currentTime);
                    currentTime += current.processBurst();
                    processIoQ(1);
                    remainingBurstTime -= 1;
                }
                // Remove from the current queue
                queue.remove(current);

                // Downgrade process to lower queue
                if (queueLevel == 1) {
                    current.setBurstTime(remainingBurstTime); // Set new remaining time
                    readyQ2.add(current);
                } else if (queueLevel == 2) {
                    current.setBurstTime(remainingBurstTime); // Set new remaining time
                    readyQ3.add(current);
                }
            }
        }
    }

    private void processQueueFCFS(Queue<ProcessModule> queue) {
        if (!queue.isEmpty()) {
            Iterator<ProcessModule> iterator = queue.iterator();
            while (iterator.hasNext()) {
                ProcessModule current = iterator.next();
                while (current.notZero()) {
                    stats.get(current.getProcessIndex()).setRespondTime(currentTime);
                    currentTime += current.processBurst();
                    processIoQ(1); // Simulate I/O processing (details omitted for brevity)
                }
                iterator.remove(); // Remove the completed process from the queue
            }
        }
    }

    @Override
    public void processIoQ(int burst) {
        if (!ioQ.isEmpty()) {
            for (ProcessModule io : ioQ) {
                io.ioTimeProcess(burst);
            }
        }
    }

    @Override
    public void removeProcessFromIoQ() {
        if (!ioQ.isEmpty()) {
            Iterator<ProcessModule> ioIterator = ioQ.iterator();
            while (ioIterator.hasNext()) {
                ProcessModule currentIO = ioIterator.next();
                if (currentTime == currentIO.getIoCompletionTime()) {
                    ioIterator.remove();
                    addProcessToQueue();
                }
            }

            if (readyQ3.isEmpty()) {
                int io = currentTime;
                currentTime = idleTime();
                this.idleTime += (currentTime - io);
                processIoQ(currentTime - io);
                removeProcessFromIoQ();//FIXME recursion might make infinite loop
            }//else if (readyQ2.isEmpty()) {
//                int io = currentTime;
//                currentTime = idleTime();
//                this.idleTime += (currentTime - io);
//                processIoQ(currentTime - io);
//                removeProcessFromIoQ();
//            }else if (readyQ1.isEmpty()) {
//                int io = currentTime;
//                currentTime = idleTime();
//                this.idleTime += (currentTime - io);
//                processIoQ(currentTime - io);
//                removeProcessFromIoQ();
//            }
        }
    }

    @Override
    public void checkEmptyProcess() {
        Iterator<Process> iterator = processes.iterator();
        while (iterator.hasNext()) {
            Process current = iterator.next();
            List<Integer> processInReadyQ = new ArrayList<>();
            if (!readyQ1.isEmpty()) {
                for (ProcessModule inQ : readyQ1) {
                    processInReadyQ.add(inQ.getProcessID());
                }
            } else if (!readyQ2.isEmpty()){
                for (ProcessModule inQ : readyQ2) {
                    processInReadyQ.add(inQ.getProcessID());
                }
            } else {
                for (ProcessModule inQ : readyQ3) {
                    processInReadyQ.add(inQ.getProcessID());
                }
            }

            if (current.emptyModule() && !processInReadyQ.contains(current.getProcessID())) {
                stats.get(current.getProcessIndex()).setTurnaroundTime(currentTime);
                completedProcesses.add("P" + current.getProcessID());
                iterator.remove();
            }
        }
    }

//    @Override
//    public void checkEmptyProcess() {
//        Iterator<Process> iterator = processes.iterator();
//        while (iterator.hasNext()) {
//            Process current = iterator.next();
//            List<Integer> processInReadyQ = new ArrayList<>();
//            if (!readyQ1.isEmpty()) {}
//                for (ProcessModule inQ : readyQ1) {
//                     processInReadyQ.add(inQ.getProcessID());
//                }
//            }else if (!readyQ2.isEmpty()){
//                for (ProcessModule inQ : readyQ2) {
//                    processInReadyQ.add(inQ.getProcessID());//FixMe probably need to write a processInReadyQ2 and 3.
//                }
//            }else{
//                for (ProcessModule inQ : readyQ3) {
//                    processInReadyQ.add(inQ.getProcessID());
//                 }
//
//            if (current.emptyModule() && !processInReadyQ.contains(current.getProcessID())) {
//                stats.get(current.getProcessIndex()).setTurnaroundTime(currentTime);
//                completedProcesses.add("P" + current.getProcessID());
//                iterator.remove();
//            }
//        }
//    }

    @Override
    public int idleTime() {
        ProcessModule head = ioQ.peek();
        if(head != null){
            int idle = head.getIoCompletionTime();
            if (readyQ1.isEmpty()) {
                for (ProcessModule current : ioQ) {
                    if (idle > current.getIoCompletionTime()) {
                        idle = current.getIoCompletionTime();
                    }
                }
            }else if (readyQ2.isEmpty()) {
                for (ProcessModule current : ioQ) {
                    if (idle > current.getIoCompletionTime()) {
                        idle = current.getIoCompletionTime();
                    }
                }
            }else if (readyQ3.isEmpty()) {
                for (ProcessModule current : ioQ) {
                    if (idle > current.getIoCompletionTime()) {
                        idle = current.getIoCompletionTime();
                    }
                }
            }
            return idle;
        }
        else{
            // you should decide what to return when ioQ is empty.
            // for example, you can return -1 or throw an exception.
            return -1;
        }
    }

    @Override
    public boolean isInIoQueue(int processID) {
        if (ioQ.isEmpty()) {
            return false;
        }
        for (ProcessModule current : ioQ) {
            if (current.getProcessID() == processID) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isInReadyQ(int processID) {
//        for (ProcessModule current : readyQ) {
//            if (current.getProcessID() == processID) {
//                return true;
//            }
//        }
        return false;    }


    public boolean isInReadyQueue(int processID,Queue<ProcessModule> readyQ) {
        for (ProcessModule current : readyQ) {
            if (current.getProcessID() == processID) {
                return true;
            }
        }
        return false;
    }

    public String printProcess() {
        StringBuilder output = new StringBuilder();
        Queue<ProcessModule> print1 = new ArrayDeque<>(readyQ1);
        Queue<ProcessModule> print2 = new ArrayDeque<>(readyQ2);
        Queue<ProcessModule> print3 = new ArrayDeque<>(readyQ3);
        if (printCurrenTime == true) {
            output.append("Current Time: ").append(currentTime).append("\n");
        }
        if (printCurrentProcess == true) {
            if (readyQ1.isEmpty()) {
                output.append("Next process on the CPU: [idle]\n");
            } else {
                output.append("Next process on the CPU: P").append(Objects.requireNonNull(print1.poll()).getProcessID());
                output.append("\n");
            }
            output.append("..................................................\n");
        }
        if (printReadyQueue == true) {
            if (readyQ1.isEmpty()) {
                output.append("List of processes in the ready queue: \n");
                output.append("Process\tBurst\n");
                output.append("\t[empty]\n");
            } else {
                output.append("List of processes in the ready queue: \n");
                output.append("Process\tBurst\n");
                for (ProcessModule current : print1) {
                    output.append("P").append(current.getProcessID());
                    output.append("\t\t").append(current.getBurstTime());
                    output.append("\n");
                }
            }
            output.append("..................................................\n");
        }
        if (printIoProcess == true) {
            if (ioQ.isEmpty()) {
                output.append("List of processes in I/O: \n");
                output.append("Process\tBurst\n");
                output.append("\t[empty]\n");
            } else {
                output.append("List of processes in I/O: \n");
                output.append("Process\tBurst\n");
                for (ProcessModule current : ioQ) {
                    output.append("P").append(current.getProcessID());
                    output.append("\t\t").append(current.getIoTime()).append("\n");
                }
            }
            output.append("..................................................\n");
        }
        if (printCompleted == true) {
            if (!completedProcesses.isEmpty()) {
                output.append("Completed: ").append(Arrays.toString(completedProcesses.toArray())).append("\n");
                output.append("::::::::::::::::::::::::::::::::::::::::::::::::::\n");
            }
        }
        System.out.println(output);
        return output.toString();
    }

    public String printCompleted() {
        StringBuilder output = new StringBuilder();
        if (printCompleted == true) {
            output.append("Finished\n");
            output.append("Total Time:\t").append(currentTime).append("\n");
            output.append("CPU Utilization:\t");
            output.append(String.format("%.4f", (currentTime - idleTime) * 100 / currentTime)).append("%\n");
            System.out.println(output);
        }
        return output.toString();
    }

    public String getStatistic() {

        double wait = 0;
        double turnaround = 0;
        double respond = 0;
        int totalProcess = 0;

        StringBuilder output = new StringBuilder();

        output.append("Waiting Times \t\t");
        for (Statistics current : stats) {
            output.append("P").append(current.getProcessID()).append("\t");
        }
        output.append("\n");
        output.append("\t\t\t\t\t");
        for (Statistics current : stats) {
            output.append(current.getWaitingTime()).append("\t");
            wait += current.getWaitingTime();
            totalProcess++;
        }
        output.append("\n");
        output.append("Average Wait: \t\t").append(wait / totalProcess).append("\n");

        output.append("Turnaround Times \t");
        for (Statistics current : stats) {
            output.append("P").append(current.getProcessID()).append("\t");
        }
        output.append("\n");
        output.append("\t\t\t\t\t");
        for (Statistics current : stats) {
            output.append(current.getTurnaroundTime()).append("\t");
            turnaround += current.getTurnaroundTime();
        }
        output.append("\n");
        output.append("Average Turnaround: ").append(turnaround / totalProcess);
        output.append("\n");

        output.append("Response Times \t\t");
        for (Statistics current : stats) {
            output.append("P").append(current.getProcessID()).append("\t");
        }
        output.append("\n");
        output.append("\t\t\t\t\t");
        for (Statistics current : stats) {
            output.append(current.getRespondTime()).append("\t");
            respond += current.getRespondTime();
        }
        output.append("\n");
        output.append("Average Response: \t").append(respond / totalProcess);
        output.append("\n");
        System.out.println(output);
        return output.toString();
    }
}
