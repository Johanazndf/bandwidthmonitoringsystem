import oshi.SystemInfo;
import oshi.hardware.NetworkIF;

public class NetworkMonitor {
    private NetworkIF networkIF;
    private long prevRecv = 0;
    private long prevSent = 0;

    public NetworkMonitor() {
        SystemInfo si = new SystemInfo();
        // Pick the first active interface with IPv4 and UP status
        networkIF = si.getHardware().getNetworkIFs().stream()
                .filter(n -> n.getIPv4addr().length > 0 && n.getIfOperStatus() == NetworkIF.IfOperStatus.UP)
                .findFirst()
                .orElse(null);

        if (networkIF != null) {
            networkIF.updateAttributes();
            prevRecv = networkIF.getBytesRecv();
            prevSent = networkIF.getBytesSent();
        }
    }

    public double getDownloadSpeed() {
        if (networkIF == null) return 0;
        networkIF.updateAttributes();
        long currRecv = networkIF.getBytesRecv();
        double speed = (currRecv - prevRecv) / 1024.0 / 1024.0; // MB/s
        prevRecv = currRecv;
        return Math.max(speed, 0);
    }

    public double getUploadSpeed() {
        if (networkIF == null) return 0;
        networkIF.updateAttributes();
        long currSent = networkIF.getBytesSent();
        double speed = (currSent - prevSent) / 1024.0 / 1024.0; // MB/s
        prevSent = currSent;
        return Math.max(speed, 0);
    }

    public String getNetworkInterfaceName() {
        return networkIF != null ? networkIF.getName() : null;
    }
}