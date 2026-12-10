// Lot KICK-2: lists every kick voice the app can play, per style (used by scripts/bench/kick-dry.sh).
// Prints TSV: style, bpm, role, kind, "v=voice p=value ...", or style, bpm, "pack", pack id.
import com.pocketstudio.model.*;
var SW = StarterWizard.INSTANCE;
var SD = StudioDrums.INSTANCE;
String fmt(PadVoice v) {
  var b = new StringBuilder();
  for (var e : v.getParams().entrySet()) b.append(" ").append(e.getKey()).append("=").append(e.getValue());
  return v.getKind() + "\t" + b.toString().trim();
}
for (var s : SW.getSTYLES()) {
  var h = new Harmony(s.getMelody().getRoot(), Scale.Minor, false);
  var bpm = s.getBpm();
  var k = SD.kickVoice(s, h);
  if (k != null) System.out.println(s.getId() + "\t" + bpm + "\tkick\t" + fmt(k));
  System.out.println(s.getId() + "\t" + bpm + "\t808\t" + fmt(SD.voice808(s, h)));
  // The rumble only plays in styles whose recipe has a Rumble line.
  var rumble = false;
  for (var l : s.getLines()) if (l.getRole().name().equals("Rumble")) rumble = true;
  if (rumble) System.out.println(s.getId() + "\t" + bpm + "\trumble\t" + fmt(SD.rumbleVoice(s, h)));
  System.out.println(s.getId() + "\t" + bpm + "\tpack\t" + s.getKit().get(StarterWizard.Role.Kick));
}
/exit
