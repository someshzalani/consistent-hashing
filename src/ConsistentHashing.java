import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.SortedMap;
import java.util.TreeMap;

public class ConsistentHashing {
    private final TreeMap<Long, String> ring ;
    private final int numOfNodes;
    private final MessageDigest md;
    public ConsistentHashing(int noOfNodes)throws NoSuchAlgorithmException {
        this.ring = new TreeMap<>();
        this.numOfNodes = noOfNodes;
        this.md = MessageDigest.getInstance("MD5");
    }
    public void addServer(String host){
        for( int i =0;i<numOfNodes;i++){
            long hash  = generateHash(host+i);
            ring.put(hash,host);
        }
    }
    public void removeServer(String host){
        for( int i =0;i<numOfNodes;i++){
            long hash  = generateHash(host+i);
            ring.remove(hash);
        }
    }
    public String getServer(String key){
        if (ring.isEmpty()){
            return null;
        }
        long hash = generateHash(key);
        if(!ring.containsKey(hash)){
            SortedMap<Long, String> sm = this.ring.tailMap(hash);
            if (sm.isEmpty()){
                return this.ring.firstEntry().getValue();
            } else {
                return sm.firstEntry().getValue();
            }
        } else {
            return ring.get(hash);
        }
    }
    private long generateHash(String key) {
        md.reset();
        md.update(key.getBytes());
        byte[] digest = md.digest();
        long hash = ((long) (digest[3] & 0xFF) << 24) |
                ((long) (digest[2] & 0xFF) << 16) |
                ((long) (digest[1] & 0xFF) << 8) |
                ((long) (digest[0] & 0xFF));
        return hash;
    }
    public static void main(String[] args) throws Exception {
        ConsistentHashing ch = new ConsistentHashing(3);
        ch.addServer("server1");
        ch.addServer("server2");
        ch.addServer("server3");

        System.out.println("key1 is present on server : " + ch.getServer("key1"));
        System.out.println("key67890 is present on server : " + ch.getServer("key67890"));
        
        ch.removeServer("server1");
        System.out.println("After removing server1");

        System.out.println("key1 is present on server : " + ch.getServer("key1"));
        System.out.println("key67890 is present on server : " + ch.getServer("key67890"));

        ch.addServer("server1");
        System.out.println("After adding server1 again");

        System.out.println("key1 is present on server : " + ch.getServer("key1"));
        System.out.println("key67890 is present on server : " + ch.getServer("key67890"));

    }
}
