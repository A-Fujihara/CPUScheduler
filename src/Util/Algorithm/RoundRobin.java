/**
 * By Ratanachat Saelee
 */
package Util.Algorithm;


import Util.Process;
import Util.ProcessModule;
import Util.Statistics;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Implements the Round Robin scheduling algorithm.
 * This algorithm assigns a fixed time quantum to each process in the ready queue and cycles through them.
 */
public class RoundRobin implements Algorithm {
    final Queue<ProcessModule> readyQ;
    final Queue<ProcessModule> ioQ;
    private final Queue<Process> processes;
    final ArrayList<String> completedProcesses;
    private final List<Statistics> stats;
    private int currentTime;
    private final int quantum;
    private double idleTime;
    private final boolean printCurrenTime;
    private final boolean printCurrentProcess;
    private final boolean printReadyQueue;
    private final boolean printIoProcess;
    private final boolean printCompleted;

    /**
     * Constructs a RoundRobin scheduler with the specified parameters.
     *
     * @param processes          The list of processes to schedule.
     * @param quantum            The time quantum for the Round Robin scheduling.
     * @param currentExecutionTime  Flag to print current execution time.
     * @param runningProcess        Flag to print the current running process.
     * @param readQueue             Flag to print the ready queue.
     * @param ioProcess             Flag to print the I/O processes.
     * @param completed             Flag to print completed processes.
     */
    public RoundRobin(List<Process> processes, int quantum, boolean currentExecutionTime, boolean runningProcess,
                      boolean readQueue, boolean ioProcess, boolean completed) {
        this.readyQ = new ArrayDeque<>();
        this.ioQ = new ArrayDeque<>();
        this.processes = new ArrayDeque<>();
        this.stats = new ArrayList<>();
        this.completedProcesses = new ArrayList<>();
        this.currentTime = 0;
        this.quantum = quantum;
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

    /**
     * {@inheritDoc}
     */
    @Override
    public void algorithm() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/output/RoundRobin.txt"))) {
            while (!this.processes.isEmpty()) {
                addProcessToQueue();
                checkEmptyProcess();
                if (readyQ.isEmpty()) {
                    writer.write(printProcess());
                }
                removeProcessFromIoQ();


                for (ProcessModule current : readyQ) {
                    writer.write(printProcess());
                    checkEmptyProcess();
                    if (current.getBurstTime() > quantum) {
                        for (int q = quantum; q > 0; q--) {
                            stats.get(current.getProcessIndex()).setRespondTime(currentTime);
                            currentTime += current.processBurst();
                            processIoQ(1);
                            removeProcessFromIoQ();
                        }
                        readyQ.add(readyQ.poll());
                    } else if (current.getBurstTime() <= quantum) {
                        while (current.notZero()) {
                            stats.get(current.getProcessIndex()).setRespondTime(currentTime);
                            currentTime += current.processBurst();
                            processIoQ(1);
                            removeProcessFromIoQ();
                        }
                        if (!current.notZero()) {
                            readyQ.remove(current);
                            addProcessToQueue();
                        }
                    }
                }
            }
            writer.write(printCompleted());
            writer.write(getStatistic());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * {@inheritDoc}
     */
    @Override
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

    /**
     * {@inheritDoc}
     */
    @Override
    public void processIoQ(int burst) {
        if (!ioQ.isEmpty()) {
            for (ProcessModule io : ioQ) {
                io.ioTimeProcess(burst);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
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

            if (readyQ.isEmpty()) {
                int io = currentTime;
                currentTime = idleTime();
                this.idleTime += (currentTime - io);
                processIoQ(currentTime - io);
                removeProcessFromIoQ();
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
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

    /**
     * {@inheritDoc}
     */
    @Override
    public int idleTime() {
        int idle = Objects.requireNonNull(ioQ.peek()).getIoCompletionTime();
        if (readyQ.isEmpty()) {
            for (ProcessModule current : ioQ) {
                if (idle > current.getIoCompletionTime()) {
                    idle = current.getIoCompletionTime();
                }
            }
        }
        return idle;
    }

    /**
     * {@inheritDoc}
     */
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


    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isInReadyQ(int processID) {
        for (ProcessModule current : readyQ) {
            if (current.getProcessID() == processID) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String printProcess() {
        StringBuilder output = new StringBuilder();
        Queue<ProcessModule> print = new ArrayDeque<>(readyQ);
        if (printCurrenTime == true) {
            output.append("Current Time: ").append(currentTime).append("\n");
        }
        if (printCurrentProcess == true) {
            if (readyQ.isEmpty()) {
                output.append("Next process on the CPU: [idle]\n");
            } else {
                output.append("Next process on the CPU: P").append(Objects.requireNonNull(print.poll()).getProcessID());
                output.append("\n");
            }
            output.append("..................................................\n");
        }
        if (printReadyQueue == true) {
            if (readyQ.isEmpty()) {
                output.append("List of processes in the ready queue: \n");
                output.append("Process\tBurst\n");
                output.append("\t[empty]\n");
            } else {
                output.append("List of processes in the ready queue: \n");
                output.append("Process\tBurst\n");
                for (ProcessModule current : print) {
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

    /**
     * {@inheritDoc}
     */
    @Override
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

    /**
     * {@inheritDoc}
     */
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
        System.out.println(output);
        return output.toString();
    }
}
