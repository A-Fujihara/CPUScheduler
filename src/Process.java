package src;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public class Process {
    private final int processID;
    private final int processIndex;
    private final Deque<ProcessModule> process;


    public Process (int processID, List<Integer> burstTime) {
        this.processID = processID;
        this.processIndex = processID - 1;
        process = new ArrayDeque<>();

        for (int i = 0; i < burstTime.size(); i++) {
            ProcessModule burstModule;
            if (i % 2 == 0) {
                burstModule = new ProcessModule(burstTime.get(i), false, processID, processIndex);
            } else {
                burstModule = new ProcessModule(burstTime.get(i), true, processID, processIndex);
            }
            process.offer(burstModule);
        }
    }

//    public void executeBurst() {
//        ProcessModule currentModule = process.peek();
//        assert currentModule != null;
//        if (!currentModule.ioModule()) {
//            currentModule = process.poll();
//            assert currentModule != null;
//            while (currentModule.getBurstTime() != 0) {
//                currentModule.processBurst();
//            }
//        }
//    }
//
//    public void executeBurst(int timeQ) {
//        ProcessModule currentModule = process.peek();
//        assert currentModule != null;
//        if (!currentModule.ioModule() && currentModule.getBurstTime() - timeQ >= 0) {
//            currentModule = process.poll();
//            assert currentModule != null;
//            while (timeQ != 0) {
//                timeQ--;
//
//                currentModule.processBurst();
//            }
//        } else {
//            System.out.println("error: negative burst");
//        }
//    }
//
//    public void executeIO() {
//        ProcessModule currentModule = process.peek();
//        assert currentModule != null;
//        if (currentModule.ioModule()) {
//            currentModule = process.poll();
//            assert currentModule != null;
//            while (currentModule.getBurstTime() != 0) {
//                currentModule.processBurst();
//            }
//        }
//    }
//
//    public void executeIO(int timeQ) {
//        ProcessModule currentModule = process.peek();
//        assert currentModule != null;
//        if (currentModule.ioModule() && currentModule.getBurstTime() - timeQ >= 0) {
//            currentModule = process.poll();
//            assert currentModule != null;
//            while (timeQ != 0) {
//                timeQ--;
//                currentModule.processBurst();
//            }
//        } else {
//            System.out.println("error: negative io burst");
//        }
//    }


    public ProcessModule addModule() {
        return process.poll();
    }
    public boolean emptyModule() {
        return !process.iterator().hasNext();
    }

    public ProcessModule peekModule() {
        return process.peek();
    }

    public Integer checkBurstTimeModule() {
        return Objects.requireNonNull(process.peek()).getBurstTime();
    }

    public boolean isIoModule() {
        return Objects.requireNonNull(process.peek()).ioModule();
    }

    public Boolean isEmptyProcessModule() {
        return !process.iterator().hasNext();
    }


    public int getProcessID() {
        return processID;
    }

    public int getProcessIndex() {
        return processIndex;
    }
}
