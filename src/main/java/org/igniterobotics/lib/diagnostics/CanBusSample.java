package org.igniterobotics.lib.diagnostics;

import com.ctre.phoenix6.CANBus;
import edu.wpi.first.hal.can.CANStatus;

/**
 * A CAN bus is a CAN (Controller Area Network) that uses a set of wires (a bus) to communicate between controllers.
 * Every device (roboRIO, CANivore, motors, etc.) is called a CAN node and contains a controller (e.g. TalonFX for motors).
 * Usually these controllers are embedded.
 * 
 * <p> However, only controllers on "interface" devices (i.e. roboRIO or CANivores) will send commands 
 * to other devices because they are connected to the robot's main processor or "brain" (on the roboRIO).
 *
 * <p> This class represents a standardized CAN health reading of these "interface" controllers.
 * Each reading contains the following elements:
 * 
 * <p> <B> (1) "Utilization" <B> - Percent in decimal format, that is, 0 to 1, 
 * of the CAN bus bandwith that is currently being utilized by ALL devices on the bus.
 * Generally, one should aim to keep this below 90% or 0.9.
 * 
 * <p> <B> (2) "Bus Off Count" <B> - Number of times the given "interface" controller has entered "bus off" mode.
 * A controller in "bus off" mode ceases all of its bus activity.
 * These controllers enter "bus off" mode when their transmit error counter (TEC) is too high as to spare the CAN Bus
 * futher junk traffic. These controllers can eventually recover with power-cycling if fault causing the errors if fixed,
 * so this value can technically be bigger than 1. However, any value above 0 is extremely bad as that means some fault is
 * causing the robot's "brain" to intermittently stop communicating with all devices on the relevant CAN bus.
 * 
 * <p> <B> (3) "TX-Full Count" <B> - Each controller has a transmit (FIFO) queue that contains the messages it intends to send
 * if the CAN Bus has enough bandwith. If the CAN Bus experiences a burst of traffic, then there is a chance that the queue
 * will build up without sending and poping messages. If the burst is sustained and the queue overflows, it is called a
 * "TX-Full" event, and each individual controller count the number of such events that occured.
 * 
 * <p> <B> (4) "Receive Error Count" <B> - Also known as REC. It is a counter that increases the more "receive errors" the given 
 * controller reports. A receive error occurs whenever the controller experiences a problem with receiving an incoming CAN frame. 
 * This is not a lifetime error counter as the counter decreases when the controller successfully receives a CAN frame.
 * 
 * <p> <B> (5) "Transmit Error Count" <B> - Also know as TEC. It is a counter that increases the more "transmit errors" the given
 * controller reports. A transmit error occurs whenever the controller experiences a problem with trasmiting a CAN frame/message.
 * This is not a lifetime error counter as the counter decreases when the controller successfully trasmits a CAN frame/message.
 * 
 * <p> <B> (6) "Status" <B> - The "status" is the Phoenix status code of the read. Only useful for Canivores.
 * Non-zero outputs indicate something was wrong with the controller's reading its own status.
 */
public record CanBusSample(
    double utilization,
    long busOffCount,
    long txFullCount,
    long receiveErrorCount,
    long transmitErrorCount,
    long statusCode) {

  /** Grabs a health reading of the roboRIO bus, from {@code RobotController.getCANStatus()}. */
  public static CanBusSample fromRio(CANStatus status) {
    return new CanBusSample(
        status.percentBusUtilization,
        status.busOffCount,
        status.txFullCount,
        status.receiveErrorCount,
        status.transmitErrorCount,
        0);
  }

  /** A CANivore, from {@code CANBus.getStatus()}. */
  public static CanBusSample fromCanivore(CANBus.CANBusStatus status) {
    return new CanBusSample(
        status.BusUtilization,
        status.BusOffCount,
        status.TxFullCount,
        status.REC,
        status.TEC,
        status.Status == null ? -1 : status.Status.value);
  }
}
