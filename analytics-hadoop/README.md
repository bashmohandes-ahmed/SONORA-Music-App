# SONORA Hadoop Analytics

Requires JDK 17 and Maven. Hadoop 3.4.1 dependencies are resolved by Maven; no Hadoop distribution is bundled.

## Build
`mvn clean package` creates `target/sonora-hadoop-analytics-1.1.0.jar`.

## Local Mode (one machine)
The project packages `core-site.xml` and `mapred-site.xml` with `fs.defaultFS=file:///` and `mapreduce.framework.name=local`.
Run from PowerShell at repository root:
```powershell
.\scripts\build-hadoop.ps1
.\scripts\run-hadoop.ps1 -Mode song
.\scripts\run-hadoop.ps1 -Mode user -OutputPath output/users
.\scripts\run-hadoop.ps1 -Mode event -OutputPath output/events
```
Modes: `song` / `top` (counts by song ID), `user` (counts by user ID), `event` (counts by event type). Output is Hadoop TextOutputFormat (`part-r-00000`). Remove/rename an existing output directory before rerunning.

## Windows notes
For the Java Local Mode job, a JDK 17 and Maven are sufficient when running the shaded JAR. To use the Hadoop CLI, configure `HADOOP_HOME` to a compatible Hadoop 3.4.1 distribution and add `%HADOOP_HOME%\bin` to `PATH`. Some native Windows Hadoop operations require a compatible `winutils.exe` in `%HADOOP_HOME%\bin`; it is not needed for every local filesystem workflow and must match the Hadoop build. Do not download arbitrary winutils binaries. `JAVA_HOME` should point to the JDK root, not its `bin` directory.
