package dev.chaosclient.morph.animation;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BedrockAnimationLoaderTest {
    @Test
    void parsesBoneChannelsAndInterpolatesBetweenKeyframes() {
        var clips = BedrockAnimationLoader.parse(JsonParser.parseString("""
                {
                  "format_version": "1.8.0",
                  "animations": {
                    "animation.test.walk": {
                      "animation_length": 2.0,
                      "loop": true,
                      "bones": {
                        "right_arm": {
                          "rotation": {
                            "0.0": [0, 0, 0],
                            "2.0": [0, 90, 0]
                          },
                          "position": [0, 1, 0],
                          "scale": [1, 1, 1]
                        }
                      }
                    }
                  }
                }
                """));

        var clip = clips.getFirst();
        assertEquals("animation.test.walk", clip.id());
        assertTrue(clip.loop());
        assertEquals(2.0f, clip.length(), 0.0001f);
        var pose = clip.sample("right_arm", 1.0f);
        assertEquals(45.0f, pose.rotation().y(), 0.0001f);
        assertEquals(1.0f, pose.position().y(), 0.0001f);
        assertEquals(1.0f, pose.scale().x(), 0.0001f);
    }

    @Test
    void supportsStepKeyframesAndClampsNonLoopingClips() {
        var clip = BedrockAnimationLoader.parse(JsonParser.parseString("""
                {"animations":{"animation.test.once":{
                  "animation_length":1,
                  "loop":false,
                  "bones":{"head":{"rotation":{
                    "0.0":{"post":[0,0,0],"lerp_mode":"step"},
                    "0.5":[0,30,0],
                    "1.0":[0,60,0]
                  }}}
                }}}
                """)).getFirst();

        assertEquals(0.0f, clip.sample("head", 0.25f).rotation().y(), 0.0001f);
        assertEquals(60.0f, clip.sample("head", 5.0f).rotation().y(), 0.0001f);
    }

    @Test
    void wrapsLoopingClipTime() {
        var clip = BedrockAnimationLoader.parse(JsonParser.parseString("""
                {"animations":{"animation.test.loop":{
                  "animation_length":2,
                  "loop":true,
                  "bones":{"root":{"rotation":{"0":[0,0,0],"2":[0,90,0]}}}
                }}}
                """)).getFirst();

        assertEquals(45.0f, clip.sample("root", 3.0f).rotation().y(), 0.0001f);
    }

    @Test
    void supportsCatmullRomInterpolation() {
        var clip = BedrockAnimationLoader.parse(JsonParser.parseString("""
                {"animations":{"animation.test.curve":{
                  "animation_length":3,
                  "bones":{"head":{"rotation":{
                    "0":[0,0,0],
                    "1":{"post":[0,10,0],"lerp_mode":"catmullrom"},
                    "2":[0,20,0],
                    "3":[0,30,0]
                  }}}
                }}}
                """)).getFirst();

        float middle = clip.sample("head", 1.5f).rotation().y();
        assertTrue(middle > 10.0f && middle < 20.0f);
    }

    @Test
    void rejectsMolangAndDuplicateKeyframeTimes() {
        assertThrows(IllegalArgumentException.class, () -> BedrockAnimationLoader.parse(
                JsonParser.parseString("""
                        {"animations":{"animation.bad":{"bones":{"root":{"rotation":{"0":"query.time"}}}}}}
                        """)));
        assertThrows(IllegalArgumentException.class, () -> BedrockAnimationLoader.parse(
                JsonParser.parseString("""
                        {"animations":{"animation.bad":{"bones":{"root":{"rotation":{"0":[0,0,0],"0.0":[1,1,1]}}}}}}
                        """)));
    }
}
