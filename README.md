
## **Overview**

This project is a simulation of a queue-based service system, designed to model how clients are processed by one or more servers over time. The simulator reproduces real-world queue behavior such as waiting lines, service times, and resource utilization.

It demonstrates concepts from data structures, algorithms, and discrete-event simulation by modeling customer arrivals, queue management, and service execution. The application can be used to analyze system performance and understand how different parameters affect waiting times and throughput.

---

## **Features**

- Simulation of client arrivals and service processing  
- Support for one or multiple service queues  
- Real-time tracking of queue length  
- Calculation of waiting times and service times  
- Performance statistics generation  
- Event-driven simulation logic  

---

## **System Model**

### **Input Flow**
Clients arrive → Join queue → Wait for service → Served → Exit system

### **Simulation Parameters**
- Arrival time / rate  
- Service time  
- Number of servers  
- Queue capacity  

---

## **Technologies Used**

- Java/Swing
 
---

## **How It Works**

### **Client Arrival**
Clients are generated according to defined arrival times and placed into the queue.

### **Queue Management**
The system processes clients in order (FIFO), assigning them to available servers when possible.

### **Service Processing**
Each client is served for a specified duration, after which they leave the system and statistics are updated.

### **Statistics Calculation**
The simulator computes metrics such as:

- Average waiting time  
- Average service time  
- Queue length over time  
- Server utilization  

---

## **Learning Objectives**

This project was created to explore:

- Queue data structure applications  
- Discrete-event simulation  
- Performance analysis of systems  
- Resource allocation strategies  
- Algorithmic problem solving  

---


