package Util.Algorithm;

import Util.PriorityProcess;
import Util.Process;
import Util.ProcessModule;
import Util.Statistics;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class PriorityScheduling implements Algorithm{
    private final List<Statistics> stats;
    final Queue<ProcessModule> readyQ;
    private int currentTime;
    final ArrayList<String> completedProcesses;
    double idleTime = 0;
    int priority;
    private final PriorityQueue<PriorityProcess> priorityProcesses;
    private final Queue<ProcessModule> ioQ;
    private final boolean printCurrenTime;
    private final boolean printCurrentProcess;
    private final boolean printReadyQueue;
    private final boolean printIoProcess;
    private final boolean printCompleted;

    public PriorityScheduling(List<PriorityProcess> priorityProcesses, boolean currentExecutionTime, boolean runningProcess,
                              boolean readQueue, boolean ioProcess, boolean completed) {
        this.stats = new ArrayList<>();
        this.readyQ = new PriorityQueue<>((p1, p2) -> Integer.compare(p2.getPriority(), p1.getPriority()));
        this.currentTime = 0;
        this.completedProcesses = new ArrayList<>();
        this.priority = priority;
        this.priorityProcesses = new PriorityQueue<>(priorityProcesses);
        this.ioQ = new ArrayDeque<>();
        this.printCurrenTime = currentExecutionTime;
        this.printCurrentProcess = runningProcess;
        this.printReadyQueue = readQueue;
        this.printIoProcess = ioProcess;
        this.printCompleted = completed;

        for (PriorityProcess process : priorityProcesses) {
//            this.processes.add(process);
            this.stats.add(new Statistics(process.getProcessID()));
        }

    }

    /**
     * Executes the scheduling algorithm.
     * This method defines the main logic for scheduling processes.
     */
    @Override
    public void algorithm() {
        if (priorityProcesses.isEmpty()) {
            System.out.println("No processes to schedule.");
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/output/SJF.txt"))) {
            while (!this.priorityProcesses.isEmpty()) { // || !this.readyQ.isEmpty() || !this.ioQ.isEmpty()

                addProcessToQueue();
                checkEmptyProcess();

                if (readyQ.isEmpty()) {
                    writer.write(printProcess());
                }
                removeProcessFromIoQ();

                while (!readyQ.isEmpty()) { //While used to prevent concurrent modification error
                    ProcessModule current = readyQ.peek();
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

            }
            writer.write(printCompleted());
            writer.write(getStatistic());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * Adds processes to the appropriate queues based on their state and characteristics.
     * Processes are added to the ready queue if they are ready to execute or to the I/O queue if they are waiting for I/O operations.
     */
    @Override
    public void addProcessToQueue() {
        for (Process process : priorityProcesses) {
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
     * Updates the remaining I/O time for processes in the I/O queue.
     *
     * @param burst The time taken for I/O operations.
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
     * Removes printCompleted processes from the I/O queue and adds them back to the ready queue.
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
     * Checks for processes that have printCompleted execution and removes them from the list of processes.
     * Also updates the turnaround time for printCompleted processes.
     */
    @Override
    public void checkEmptyProcess() {
        Iterator<PriorityProcess> iterator = priorityProcesses.iterator();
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
     * Calculates the idle time until the next process arrives in the system.
     *
     * @return The idle time until the next process arrives.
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
     * Checks if a process with the given ID is present in the I/O queue.
     *
     * @param processID The ID of the process to check.
     * @return True if the process is in the I/O queue, otherwise false.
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
     * Checks if a process with the given ID is present in the ready queue.
     *
     * @param processID The ID of the process to check.
     * @return True if the process is in the ready queue, otherwise false.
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
