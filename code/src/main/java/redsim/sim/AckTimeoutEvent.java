package redsim.sim;

import redsim.NetworkingDevice.NetworkingDevice;
import redsim.packet.Packet;
import redsim.traffic.TrafficSource;

// Source waits for ACK from Gateway and Gateway waits for ACK from Sink
public class AckTimeoutEvent extends Event {
    private int packetId;
    private NetworkingDevice device;

    public AckTimeoutEvent(int activationTime, NetworkingDevice device) {
        super(activationTime);

        this.device = device;
    }

    public void OnActivated() {
        device.OnACKTimeout(packetId);
    }
}