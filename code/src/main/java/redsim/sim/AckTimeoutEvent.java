package redsim.sim;

import redsim.NetworkingDevice.NetworkingDevice;

// Source waits for ACK from Gateway and Gateway waits for ACK from Sink
public class AckTimeoutEvent extends Event {
    private int packetId;
    private NetworkingDevice device;

    public AckTimeoutEvent(double activationTime, NetworkingDevice device) {
        super(activationTime);

        this.device = device;
    }

    public void OnActivated() {
        device.OnACKTimeout(packetId);
    }

    @Override 
    public String toString() {
        return "ACKTimeoutEvent, packetId=" + packetId +  ", device=" + device.getName() + ", " + super.toString();
    }

    public int getPacketId() {
        return packetId;
    }

    public NetworkingDevice getDevice() {
        return device;
    }
}