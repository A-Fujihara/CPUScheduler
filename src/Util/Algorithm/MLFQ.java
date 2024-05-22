package Util.Algorithm;

import Util.ProcessModule;
import Util.Process;
import Util.Statistics;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class MLFQ implements Algorithm {

    /**
     * A private final integer variable
     */
    private final int numQueue;
    /**
     * A private final ArrayList of Integers
     */
    private final ArrayList<Integer> queueTimeQuantum;
    /**
     *
     */
    private final List<Deque<Process>> queues;
    private List<Process> ioQueue;
    private final Set<Integer> completedProcess = new HashSet<>();
    private final boolean printCurrenTime;
    private final boolean printCurrentProcess;
    private final boolean printReadyQueue;
    private final boolean printIoProcess;
    private final boolean printCompleted;
    private final List<Statistics> stats;
    private final ArrayList<String> completedProcesses;
    private final Queue<Process> processes;
    private int currentTime;
    private double idleTime;
    private final Queue<ProcessModule> readyQ;
    private final int quantum = Integer.MIN_VALUE;


    public MLFQ(int numQueue, ArrayList<Integer> queueTimeQuantum, List<Process> processes, boolean printCurrenTime, boolean printCurrentProcess, boolean printReadyQueue, boolean printIoProcess, boolean printCompleted) {
        if (processes == null) {
            throw new IllegalArgumentException("Processes list cannot be null");
        }
        this.numQueue = numQueue;
        this.queueTimeQuantum = queueTimeQuantum;
        this.queues = new ArrayList<>(numQueue);
        this.printCurrenTime = printCurrenTime;
        this.printCurrentProcess = printCurrentProcess;
        this.printReadyQueue = printReadyQueue;
        this.printIoProcess = printIoProcess;
        this.printCompleted = printCompleted;
        this.stats = new ArrayList<>();
        this.completedProcesses = new ArrayList<>();
        this.processes = new ArrayDeque<>();
        this.readyQ = new ArrayDeque<>();


        // Instantiate Statistics objects for each process and add them to the stats list
        for (Process process : processes) {
            stats.add(new Statistics(process.getProcessID()));
        }

        addProcessToQueue();
        this.currentTime = 0;
        this.idleTime = 0;
        this.ioQueue = new ArrayList<>();

        for (int i = 0; i < numQueue; i++) {
            queues.add(new ArrayDeque<>());
        }
        for (Process process : processes) {
            queues.get(0).offer(process);
        }
    }
    /**
     * Executes the scheduling algorithm.
     * This method defines the main logic for scheduling processes.
     */
    @Override
    public void algorithm() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/output/MLFQ.txt"))) {
            System.out.println("Running MLFQ.txt Algorithm");

            while (!areAllQueuesEmpty() || !ioQueue.isEmpty()) {
                boolean processExecuted = false;

                // Check ready queues
                for (int i = 0; i < numQueue; i++) {
                    Deque<Process> queue = queues.get(i);

                    // Before we retrieve a timeQuantum, check current queue index and the size of queueTimeQuantum
                    System.out.println("Current queue index: " + i);
                    System.out.println("queueTimeQuantum size: " + queueTimeQuantum.size());

                    int timeQuantum = queueTimeQuantum.get(i);

                    if (!queue.isEmpty()) {
                        Process process = queue.poll();
                        if (process != null) {
                            ProcessModule module = process.peekModule();
                            if (module != null) {

                                int burstTime = module.getBurstTime();

                                if (stats.get(process.getProcessIndex()).getRespondTime() == -1) {

                                    System.out.println("Process Index: " + process.getProcessIndex());
                                    System.out.println("Stats size: " + stats.size());

                                    stats.get(process.getProcessIndex()).setRespondTime(currentTime);
                                }

                                if (i == numQueue - 1) { // If this is the last queue, then use FCFS
                                    while (burstTime > 0) {
                                        module.processBurst();
                                        burstTime--;
                                        currentTime++;
                                        processIoQ(1);
                                        removeProcessFromIoQ();
                                        if (printCurrenTime) System.out.println("MLFQ.txt - Current Time: " + currentTime);
                                        if (printCurrentProcess) System.out.println("MLFQ.txt - Current Process: " + process.getProcessID());
                                    }
                                } else {
                                    // For all other queues, use Round-robin
                                    int executedTime = Math.min(timeQuantum, burstTime);

                                    for (int t = 0; t < executedTime; t++) {
                                        module.processBurst();
                                        burstTime--;
                                        currentTime++;
                                        processIoQ(1);
                                        removeProcessFromIoQ();
                                        if (printCurrenTime) System.out.println("MLFQ.txt - Current Time: " + currentTime);
                                        if (printCurrentProcess)
                                            System.out.println("MLFQ.txt - Current Process: " + process.getProcessID());
                                    }
                                }

                                if (burstTime > 0) { //TODO look into notZero

                                    System.out.println("Current queue index + 1: " + (i + 1));
                                    System.out.println("queues size: " + queues.size());

                                    if (i + 1 < numQueue) {
                                        queues.get(i + 1).offer(process);
                                    } else {
                                        queue.offer(process);
                                    }
                                } else {
                                    completedProcess.add(process.getProcessID());
                                    int index = process.getProcessIndex();
                                    if (index >= 0 && index < stats.size()) {
                                        stats.get(index).setTurnaroundTime(currentTime);
                                    }
                                    completedProcesses.add("P" + process.getProcessID());
                                }

                                processExecuted = true;
                                break;
                            }
                        }
                    }
                }

                // Check if no process was executed and handle idle time
                if (!processExecuted) {
                    if (!ioQueue.isEmpty()) {
                        int idle = idleTime();
                        currentTime += idle;
                        processIoQ(idle);
                        removeProcessFromIoQ();
                    } else {
                        break; // Exit loop if both queues are empty
                    }
                }
            }
            writer.write(printCompleted());
            writer.write(getStatistic());

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private boolean areAllQueuesEmpty() {
        for (Deque<Process> queue : queues) {
            if (!queue.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int idleTime() {
        if (ioQueue.isEmpty()) {
            return 0; // No idle time if the I/O queue is empty
        }
        int earliestCompletionTime = Integer.MAX_VALUE;
        for (Process process : ioQueue) {
            ProcessModule module = process.peekModule();
            if (module != null && module.getIoCompletionTime() < earliestCompletionTime) {
                earliestCompletionTime = module.getIoCompletionTime();
            }
        }
        return Math.max(0, earliestCompletionTime - currentTime); // Idle time is the difference between the earliest I/O completion time and the current time, ensuring it's non-negative
    }



    /**
     * Adds processes to the appropriate queues based on their state and characteristics.
     * Processes are added to the ready queue if they are ready to execute or to the I/O queue if they are waiting for I/O operations.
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
                    ioQueue.add(process); // Add the process to ioQueue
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
        if (ioQueue != null && !ioQueue.isEmpty()) {
            for (Process io : ioQueue) {
                io.decreaseIoTime(burst);
            }
        }
    }

    /**
     * Removes printCompleted processes from the I/O queue and adds them back to the ready queue.
     */
    @Override
    public void removeProcessFromIoQ() {
        if (!ioQueue.isEmpty()) {
            Iterator<Process> ioIterator = ioQueue.iterator();
            while (ioIterator.hasNext()) {
                Process process = ioIterator.next();
                ProcessModule module = process.peekModule();
                if (module != null && currentTime == module.getIoCompletionTime()) {
                    ioIterator.remove();
                    addProcessToQueue();
                }
            }

            if (areAllQueuesEmpty()) {
                int io = currentTime;
                currentTime += idleTime();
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
     * Calculates the idle time until the next process arrives in the system.
     *
     * @return The idle time until the next process arrives.
     */

    /**
     * Checks if a process with the given ID is present in the I/O queue.
     *
     * @param processID The ID of the process to check.
     * @return True if the process is in the I/O queue, otherwise false.
     */
    @Override
    public boolean isInIoQueue(int processID) {
        if (ioQueue.isEmpty()) {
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
                output.append("Uilt.Process\tBurst\n");
                output.append("\t[empty]\n");
            } else {
                output.append("List of processes in the ready queue: \n");
                output.append("Uilt.Process\tBurst\n");
                for (ProcessModule current : print) {
                    output.append("P").append(current.getProcessID());
                    output.append("\t\t").append(current.getBurstTime());
                    output.append("\n");
                }
            }
            output.append("..................................................\n");
        }
        if (printIoProcess == true) {
            if (ioQueue.isEmpty()) {
                output.append("List of processes in I/O: \n");
                output.append("Uilt.Process\tBurst\n");
                output.append("\t[empty]\n");
            } else {
                output.append("List of processes in I/O: \n");
                output.append("Uilt.Process\tBurst\n");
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
