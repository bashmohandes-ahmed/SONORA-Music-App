package com.sonora.analytics;
/** Backwards-compatible entry point. Accepts <input> <output> or <mode> <input> <output>. */
public final class TopSongsJob {
 private TopSongsJob() {}
 public static void main(String[] args)throws Exception {
  if(args.length==2) System.exit(AnalyticsJob.run("song",args[0],args[1])?0:1);
  AnalyticsJob.main(args);
 }
}
