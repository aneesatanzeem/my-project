Drop your WAV files here. Filenames the AudioManager looks for:

  bg.wav        (also accepted: background.wav, menu.wav)  — looped on Welcome / Profile / Menu / Leaderboard
  win.wav                                                  — short SFX on a win
  lose.wav      (also accepted: loss.wav)                  — short SFX on a loss

You can also bundle them inside the JAR under /audio/ on the classpath
(NetBeans: src/audio/bg.wav and mark "src" as Source Packages root).
If a file is missing the app stays silent for that cue and keeps running.
