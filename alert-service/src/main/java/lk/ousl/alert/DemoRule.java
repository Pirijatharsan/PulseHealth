package lk.ousl.alert;

public final class DemoRule {private DemoRule(){} public static boolean flagged(Vital v){return v.heartRate()>120||v.oxygenSaturation()<90||v.temperatureC()>39;}}
