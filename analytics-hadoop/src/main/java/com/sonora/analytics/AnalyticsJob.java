package com.sonora.analytics;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.*;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

/** One-pass event aggregation: song, user, event or top-song counts. */
public final class AnalyticsJob {
  private AnalyticsJob() {}
  public static class EventMapper extends Mapper<LongWritable,Text,Text,IntWritable> {
    private static final Pattern FIELD = Pattern.compile("\"([A-Za-z]+)\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"");
    private String mode;
    @Override protected void setup(Context c) { mode=c.getConfiguration().get("sonora.analytics.mode","song"); }
    @Override public void map(LongWritable key,Text value,Context c)throws IOException,InterruptedException {
      String line=value.toString();
      Matcher m=FIELD.matcher(line); java.util.Map<String,String> fields=new java.util.HashMap<>();
      while(m.find()) fields.put(m.group(1),m.group(2));
      String field=switch(mode){case "user"->"userId";case "event"->"eventType";default->"songId";};
      String dimension=fields.get(field);
      if(dimension==null||dimension.isBlank()){
        if(mode.equals("event")) dimension="play"; // legacy records are plays
        else { c.getCounter("SONORA","MALFORMED_ROWS").increment(1); return; }
      }
      String label=switch(mode){case "user"->"user";case "event"->"event";default->"song";};
      c.write(new Text(label+":"+dimension),new IntWritable(1));
    }
  }
  public static class SumReducer extends Reducer<Text,IntWritable,Text,IntWritable> {
    @Override public void reduce(Text key,Iterable<IntWritable> values,Context c)throws IOException,InterruptedException{
      int total=0; for(IntWritable v:values) total=Math.addExact(total,v.get());
      c.write(key,new IntWritable(total));
    }
  }
  public static boolean run(String mode,String input,String output)throws Exception {
    if(!java.util.Set.of("song","top","user","event").contains(mode)) throw new IllegalArgumentException("Mode must be song, top, user, or event");
    Configuration conf=new Configuration(); conf.set("sonora.analytics.mode",mode.equals("top")?"song":mode);
    conf.set("fs.defaultFS","file:///"); conf.set("mapreduce.framework.name","local");
    Job job=Job.getInstance(conf,"SONORA "+mode+" analytics"); job.setJarByClass(AnalyticsJob.class);
    job.setMapperClass(EventMapper.class); job.setCombinerClass(SumReducer.class); job.setReducerClass(SumReducer.class);
    job.setOutputKeyClass(Text.class); job.setOutputValueClass(IntWritable.class);
    FileInputFormat.addInputPath(job,new Path(input)); FileOutputFormat.setOutputPath(job,new Path(output));
    return job.waitForCompletion(true);
  }
  public static void main(String[] args)throws Exception{
    if(args.length!=3) throw new IllegalArgumentException("Usage: hadoop jar <jar> <song|top|user|event> <input> <output>");
    System.exit(run(args[0],args[1],args[2])?0:1);
  }
}
