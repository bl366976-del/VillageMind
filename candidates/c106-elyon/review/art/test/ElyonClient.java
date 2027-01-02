package dev.villagemind.elyon;
public class ElyonClient {
 public record Pose(boolean active,String motion,int track,float seconds,float beat,int stringNo,int fret,float attack,float jaw) {}
 public static Pose pose(int n){return null;}
}
