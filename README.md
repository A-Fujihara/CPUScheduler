# CPU_SchedulerProj

### FCFS (First-Come, First-Served)

The First-Come, First-Served (FCFS) scheduling algorithm is one of the simplest types of CPU scheduling. In this approach, processes are assigned to the CPU in the order they arrive in the ready queue. When a process arrives, it is added to the end of the queue, and the CPU processes tasks based on their order of arrival. This method is easy to implement and understand, making it suitable for systems with minimal scheduling requirements. However, FCFS has significant drawbacks, including the "convoy effect," where shorter processes get stuck waiting behind longer ones, leading to inefficient CPU utilization and increased average waiting time. Because FCFS does not account for the burst times of processes, it can lead to suboptimal performance in environments with varying process lengths.

### RR (Round Robin)

The Round Robin (RR) scheduling algorithm is designed to improve fairness and responsiveness in a time-sharing system. In RR, each process is assigned a fixed time slice or quantum, during which it can use the CPU. Once a process's quantum expires, it is moved to the back of the ready queue, and the CPU is allocated to the next process in line. This cycle continues until all processes are completed. RR ensures that no process can monopolize the CPU for extended periods, making it well-suited for interactive systems where responsiveness is crucial. The primary challenge with RR is choosing an appropriate quantum size: if the quantum is too large, RR behaves like FCFS, while if it is too small, the system may spend excessive time context switching, leading to inefficiency. Proper tuning of the quantum can help balance between throughput and responsiveness.

## UML

![Blank diagram (1)](https://github.com/MarkBuster/CPU_SchedulerProj/assets/146144408/ef7adb8b-fb8d-4131-b1b4-3e5d4d2be0bb)

## Table

### Compare Results for Each Algorithms

|                           | FCFS          |RR            |SJF           |MLQ           |Priority      |MLFQ          |
| -------------             | ------------- |------------- |------------- |------------- |------------- |------------- |
|CPU utilization            | 85.34%        |92.9412%      |Content Cell  |Content Cell  |Content Cell  |Content Cell  |
|Avg Waiting time (Tw)      | 185.25        |175.5         |Content Cell  |Content Cell  |Content Cell  |Content Cell  |
|Avg Turnaround time (Ttr)  | 521.375       |511.625       |Content Cell  |Content Cell  |Content Cell  |Content Cell  |
|Avg Response time (Tr)     | 24.375        |15.75         |Content Cell  |Content Cell  |Content Cell  |Content Cell  |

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
