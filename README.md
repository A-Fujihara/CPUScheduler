# CPU_SchedulerProj

### FCFS (First-Come, First-Served)

The First-Come, First-Served (FCFS) scheduling algorithm is one of the simplest types of CPU scheduling. In this approach, processes are assigned to the CPU in the order they arrive in the ready queue. When a process arrives, it is added to the end of the queue, and the CPU processes tasks based on their order of arrival. This method is easy to implement and understand, making it suitable for systems with minimal scheduling requirements. However, FCFS has significant drawbacks, including the "convoy effect," where shorter processes get stuck waiting behind longer ones, leading to inefficient CPU utilization and increased average waiting time. Because FCFS does not account for the burst times of processes, it can lead to suboptimal performance in environments with varying process lengths.

### RR (Round Robin)

The Round Robin (RR) scheduling algorithm is designed to improve fairness and responsiveness in a time-sharing system. In RR, each process is assigned a fixed time slice or quantum, during which it can use the CPU. Once a process's quantum expires, it is moved to the back of the ready queue, and the CPU is allocated to the next process in line. This cycle continues until all processes are completed. RR ensures that no process can monopolize the CPU for extended periods, making it well-suited for interactive systems where responsiveness is crucial. The primary challenge with RR is choosing an appropriate quantum size: if the quantum is too large, RR behaves like FCFS, while if it is too small, the system may spend excessive time context switching, leading to inefficiency. Proper tuning of the quantum can help balance between throughput and responsiveness.

### Priority Scheduling

Priority Scheduling is a method of scheduling processes based on their priority. In this method, the process with the highest priority is served first. The scheduler selects the tasks to work as per the priority.
In the event of a tie, scheduling can be handled via a First-In-First-Out (FIFO) approach or a round robin approach, essentially falling back to another scheduling method to break the tie.
There are two types of priority scheduling:

1. Preemptive Priority Scheduling: If a new process arrives with a higher priority, the current process is moved to the ready queue, and CPU control is given to the new process.
2. Non-preemptive Priority Scheduling: The CPU control won't be shifted until the current process has completed.

Priority scheduling is useful in situations where certain tasks need to be given precedence over others. It's commonly used in real-time systems, embedded systems, and operating systems to ensure that tasks critical to system functionality are prioritized.
However, it can suffer from starvation (lower priority processes never execute if higher priority tasks keep arriving) and it could be challenging to assign meaningful priorities for all tasks in a larger system. It might be beneficial to combine it with other scheduling methods to mitigate these issues.

### Multilevel Feedback Queue (MLFQ)

The Multi-Level Feedback Queue (MLFQ) scheduling algorithm is a complex, priority-based scheduling algorithm commonly used in Batch environments and Operating Systems.
MLFQ comprises multiple queues, each assigned a different priority level and potentially different scheduling algorithms. The "feedback" in its name is due to how the algorithm adaptively changes the priority of a process based on its behavior, governing how the queues are utilized.

Here are the main characteristics of MLFQ scheduling:

1. Multiple Queues: As indicated by the name, MLFQ uses multiple queues to categorize processes according to their priority levels.
2. Adjustable Priorities: MLFQ dynamically adjusts the priorities of processes. A process starting at a high priority queue could be moved to a lower priority queue if it uses too much CPU time, or vice versa if it doesn't get enough CPU time.
3. Queue Scheduling: Different queues can use different scheduling algorithms. The top-level queue might use Round Robin, while lower priority queues might use FCFS.
4. Preemptive Scheduling: MLFQ is generally preemptive. If a process from a higher priority queue arrives, the process from the lower priority queue is preempted.

MLFQ is excellent in environments where a broad range of process types are to be scheduled, and each type requires a different handling. For example, an interactive process such as a text editor should have quick response times (high priority), while batch jobs can run slower in the background (low priority).
The working of MLFQ prevents "starvation" by ensuring that low priority processes get CPU time eventually. However, it can be a complex algorithm to implement due to the number of queues and the decision criteria, so it might be suited to more extensive, sophisticated systems rather than very simple ones.

## UML

![Blank diagram (1)](https://github.com/MarkBuster/CPU_SchedulerProj/assets/146144408/ef7adb8b-fb8d-4131-b1b4-3e5d4d2be0bb)

## Table

### Compare Results for Each Algorithms

|                           | FCFS          |RR            |SJF           | MLQ   | Priority | MLFQ  |
| -------------             | ------------- |------------- |------------- |-------|----------|-------|
|CPU utilization            | 85.34%        |92.9412%      |Content Cell  | 100%  | 92.86%   | 100%  |
|Avg Waiting time (Tw)      | 185.25        |175.5         |Content Cell  | 10.33 | 10.0     | 10.33 |
|Avg Turnaround time (Ttr)  | 521.375       |511.625       |Content Cell  | 10.33 | 21.67    | 10.33 |
|Avg Response time (Tr)     | 24.375        |15.75         |Content Cell  | 10.33 | 7.0      | 4.67  |

### FCFS CPU Utilization:	85.3395%

|   | Tw    |Ttr    |Tr     |
|-- | ----  | --    | --    |
|P1 |170    |395    |0      |
|P2 |164    |591    |5      |
|P3 |165    |557    |9      |
|P4 |164    |648    |17     |
|P5 |221    |530    |20     |
|P6 |230    |445    |36     |
|P7 |184    |512    |47     |
|P8 |184    |493    |61     |
|Avg|185.25 |521.375|24.375 |

### RR CPU Utilization: 92.9412%

|   | Tw    |Ttr    |Tr     |
|-- | ----  | --    | --    |
|P1 |107    |332    |0      |
|P2 |125    |552    |5      |
|P3 |203    |595    |9      |
|P4 |88     |572    |14     |
|P5 |255    |564    |17     |
|P6 |206    |421    |22     |
|P7 |249    |577    |27     |
|P8 |171    |480    |32     |
|Avg|175.5  |511.625|15.75  |
