package Util.Algorithm;

import Util.Process;
import Util.ProcessModule;
import Util.Statistics;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class SJF implements Algorithm {
    private final PriorityQueue<ProcessModule> readyQ; // Lynch pin that enables a SJF approach.
    private final Queue<ProcessModule> ioQ;
    private final Queue<Process> processes;
    private final ArrayList<String> completedProcesses;
    private final List<Statistics> stats;
    private int currentTime;
    private double idleTime;
    private final boolean printCurrenTime;
    private final boolean printCurrentProcess;
    private final boolean printReadyQueue;
    private final boolean printIoProcess;
    private final boolean printCompleted;

    public SJF(List<Process> processes, boolean currentExecutionTime, boolean runningProcess,
               boolean readQueue, boolean ioProcess, boolean completed) {
        this.readyQ = new PriorityQueue<>(Comparator.comparingInt(ProcessModule::getBurstTime));
        this.ioQ = new ArrayDeque<>();
        this.processes = new ArrayDeque<>(processes);//Processes argument is different from FCFS
        this.completedProcesses = new ArrayList<>();
        this.stats = new ArrayList<>();
        this.currentTime = 0;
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

    public void algorithm() {
        if (processes.isEmpty()) {
            System.out.println("No processes to schedule.");
            return;
        }
        System.out.println("Starting SJF algorithm execution...");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/output/SJF.txt"))) {
            while (!this.processes.isEmpty()) { // || !this.readyQ.isEmpty() || !this.ioQ.isEmpty()
                System.out.println("Inside main loop. Processes: " + processes.size() +
                        ", ReadyQ: " + readyQ.size() + ", IoQ: " + ioQ.size());
                addProcessToQueue();
                checkEmptyProcess();

                if (readyQ.isEmpty()) {
                    System.out.println("ReadyQ is empty. Printing process.");
                    writer.write(printProcess());
                }
                removeProcessFromIoQ();

                for (int i = 0; i < readyQ.size(); i++) {
                    ProcessModule current = readyQ.peek();
                    System.out.println("Inside burst loop. Processes: " + processes.size() +
                            ", ReadyQ: " + readyQ.size() + ", IoQ: " + ioQ.size());
                    writer.write(printProcess());
                    checkEmptyProcess();

                    while (current != null && current.notZero()) {
                        stats.get(current.getProcessIndex()).setRespondTime(currentTime);
                        currentTime += current.processBurst();
                        processIoQ(1);
                        removeProcessFromIoQ();
                    }

                    if (current != null && !current.notZero()) {
                        readyQ.remove(current); //removes the finished CPU process
                        addProcessToQueue();
                    }
                }
                System.out.println("After burst loop iteration. Processes: " + processes.size() +
                        ", ReadyQ: " + readyQ.size() + ", IoQ: " + ioQ.size());
            }
            writer.write(printCompleted());
            writer.write(getStatistic());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void addProcessToQueue() {
        for (Process process : processes) {
            if (!process.isEmptyProcessModule()) {
                if (!isInIoQueue(process.getProcessID()) && !process.isIoModule()) {
                    ProcessModule current = process.addModule();
                    stats.get(current.getProcessIndex()).addTotalBurstTime(current.getBurstTime());
                    readyQ.add(current);
                } else if (!isInReadyQ(process.getProcessID()) && process.isIoModule()) {
                    ProcessModule current = process.addModule();
                    stats.get(current.getProcessIndex()).addTotalBurstTime(current.getBurstTime());
                    current.setInitiatedTime(currentTime);
                    ioQ.add(current);
                }
            }
        }
    }

    public void processIoQ(int burst) {
        for (ProcessModule io : ioQ) {
            io.ioTimeProcess(burst);
        }
    }

    public void removeProcessFromIoQ() {
        Iterator<ProcessModule> ioIterator = ioQ.iterator();
        while (ioIterator.hasNext()) {
            ProcessModule currentIO = ioIterator.next();
            if (currentTime >= currentIO.getIoCompletionTime()) {
                ioIterator.remove();
                addProcessToQueue();
            }
        }

        if (readyQ.isEmpty() && !ioQ.isEmpty()) {
            int io = currentTime;
            currentTime = idleTime();
            idleTime += (currentTime - io);
            processIoQ(currentTime - io);
            removeProcessFromIoQ();
        }
    }

    public void checkEmptyProcess() {
        Iterator<Process> iterator = processes.iterator();
        while (iterator.hasNext()) {
            Process current = iterator.next();
            List<Integer> processInReadyQ = new ArrayList<>();
            for (ProcessModule inQ : readyQ) {
                processInReadyQ.add(inQ.getProcessID());
            }
            if (current.emptyModule() && !processInReadyQ.contains(current.getProcessID())) {
                stats.get(current.getProcessIndex()).setTurnaroundTime(currentTime);
                completedProcesses.add("P" + current.getProcessID());
                iterator.remove();
            }
        }
    }

    public int idleTime() {
        return ioQ.stream()
                .mapToInt(ProcessModule::getIoCompletionTime)
                .min()
                .orElse(currentTime);
    }

    public boolean isInIoQueue(int processID) {
        return ioQ.stream().anyMatch(current -> current.getProcessID() == processID);
    }

    public boolean isInReadyQ(int processID) {
        return readyQ.stream().anyMatch(current -> current.getProcessID() == processID);
    }

    @Override
    public String printProcess() {
        StringBuilder output = new StringBuilder();
        if (printCurrenTime) {
            output.append("Current Time: ").append(currentTime).append("\n");
        }
        if (printCurrentProcess) {
            if (readyQ.isEmpty()) {
                output.append("Next process on the CPU: [idle]\n");
            } else {
                output.append("Next process on the CPU: P").append(Objects.requireNonNull(readyQ.peek()).getProcessID()).append("\n");
            }
            output.append("..................................................\n");
        }
        if (printReadyQueue) {
            if (readyQ.isEmpty()) {
                output.append("List of processes in the ready queue:\n");
                output.append("Process\tBurst\n");
                output.append("[empty]\n");
            } else {
                output.append("List of processes in the ready queue:\n");
                output.append("Process\tBurst\n");
                for (ProcessModule current : readyQ) {
                    output.append("P").append(current.getProcessID()).append("\t").append(current.getBurstTime()).append("\n");
                }
            }
            output.append("..................................................\n");
        }
        if (printIoProcess) {
            if (ioQ.isEmpty()) {
                output.append("List of processes in I/O:\n");
                output.append("Process\tBurst\n");
                output.append("[empty]\n");
            } else {
                output.append("List of processes in I/O:\n");
                output.append("Process\tBurst\n");
                for (ProcessModule current : ioQ) {
                    output.append("P").append(current.getProcessID()).append("\t").append(current.getIoTime()).append("\n");
                }
            }
            output.append("..................................................\n");
        }
        if (printCompleted) {
            if (!completedProcesses.isEmpty()) {
                output.append("Completed: ").append(Arrays.toString(completedProcesses.toArray())).append("\n");
                output.append("::::::::::::::::::::::::::::::::::::::::::::::::::\n");
            }
        }
        return output.toString();
    }



    @Override
    public String printCompleted() {
        StringBuilder output = new StringBuilder();
        if (printCompleted) {
            output.append("Finished\n");
            output.append("Total Time:\t").append(currentTime).append("\n");
            output.append("CPU Utilization:\t");
            output.append(String.format("%.4f", (currentTime - idleTime) * 100 / currentTime)).append("%\n");
        }
        return output.toString();
    }

    @Override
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

        return output.toString();
    }
}

