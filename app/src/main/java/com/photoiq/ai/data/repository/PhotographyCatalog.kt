package com.photoiq.ai.data.repository

import com.photoiq.ai.R
import com.photoiq.ai.domain.model.AiPhotographyGuidance
import com.photoiq.ai.domain.model.AiSource
import com.photoiq.ai.domain.model.PhotoAnalysisMetrics
import com.photoiq.ai.domain.model.PhotographyMode
import com.photoiq.ai.domain.model.PhotographyTip
import com.photoiq.ai.domain.model.PoseGuideItem
import com.photoiq.ai.domain.model.SceneGuideProfile

object PhotographyCatalog {

    val dailyTips: List<PhotographyTip> = listOf(
        PhotographyTip(
            id = "rule_of_thirds",
            title = "Use the Rule of Thirds",
            summary = "Place your subject along the grid lines for a more balanced and professional look.",
            detail = "Imagine two horizontal and two vertical lines dividing your frame into nine equal sections. Aligning eyes, horizons, or focal silhouettes along these intersections adds natural tension and visual flow.",
            exampleInstruction = "Enable the 3×3 Grid in AI Camera and align horizons along the lower or upper third rather than dead center."
        ),
        PhotographyTip(
            id = "leading_lines",
            title = "Follow Leading Lines",
            summary = "Use paths, staircases, shorelines, or temple corridors to draw eyes toward your subject.",
            detail = "Diagonal and converging lines create depth in flat 2D images. Crouch lower to exaggerate foreground lines leading cleanly into your main subject.",
            exampleInstruction = "Stand slightly off-axis from a pathway or bridge rail and place your subject where the lines converge."
        ),
        PhotographyTip(
            id = "golden_hour",
            title = "Chase Golden Hour Light",
            summary = "Shoot within 45 minutes after sunrise or before sunset for warm directional glow.",
            detail = "Low-angle sunlight creates soft wrap-around shadows, warm skin tones, and luminous rim light on hair, leaves, and stone architecture.",
            exampleInstruction = "Position your subject at a 45° angle to the sun and lower exposure compensation slightly (-0.3 EV) to protect sky color."
        ),
        PhotographyTip(
            id = "symmetry",
            title = "Frame with Symmetry",
            summary = "Reflections in calm water and temple arches reward centered, level framing.",
            detail = "Unlike Rule-of-Thirds scenes, architectural corridors and mirror lakes shine when the horizon sits flat at 0° tilt and vertical pillars stay parallel.",
            exampleInstruction = "Turn on the Level Indicator in AI Camera until the horizon bar turns green before pressing the shutter."
        ),
        PhotographyTip(
            id = "framing",
            title = "Natural Sub-Framing",
            summary = "Shoot through archways, tree branches, or doorways to isolate your subject.",
            detail = "Foreground frames eliminate distracting edges and immediately direct viewer attention straight to the illuminated subject inside the frame.",
            exampleInstruction = "Keep the foreground archway slightly darker or softly out of focus while tapping to focus on the subject."
        ),
        PhotographyTip(
            id = "depth_of_field",
            title = "Create Foreground Separation",
            summary = "Keep distance between your subject and the background for creamy optical depth.",
            detail = "Even without synthetic portrait blur, stepping closer to your subject while placing the background far behind produces real lens falloff.",
            exampleInstruction = "Move 1–2 steps closer or use 2× zoom if your lens supports it, keeping background trees or lights well behind."
        )
    )

    val poseGuides: List<PoseGuideItem> = listOf(
        PoseGuideItem(
            id = "single_portrait",
            category = "Single Portraits",
            title = "Three-Quarter Natural Angle",
            summary = "Relaxed torso angled 35° away from the lens with chin gently lifted toward key light.",
            steps = listOf(
                "Angle shoulders ~35° instead of facing straight into the camera.",
                "Shift weight onto the back foot so posture looks natural and unforced.",
                "Turn chin back toward the softest light source and tap to focus on the nearer eye."
            ),
            cameraAngleTip = "Shoot at eye level or slightly below shoulder height to add subtle presence.",
            previewDrawable = R.drawable.photo_portrait
        ),
        PoseGuideItem(
            id = "couple_pose",
            category = "Couple Poses",
            title = "Shared Horizon Connection",
            summary = "Stagger shoulder heights slightly and let both people focus on each other or the horizon.",
            steps = listOf(
                "Stand close enough that shoulders overlap gently, avoiding stiff side-by-side gaps.",
                "Have one person step half a pace ahead for layered depth.",
                "Capture natural conversation or walking motion in burst shots."
            ),
            cameraAngleTip = "Step back slightly and use a 3×3 vertical third to leave scenic sky breathing room.",
            previewDrawable = R.drawable.photo_hero_sunset
        ),
        PoseGuideItem(
            id = "friends_pose",
            category = "Friends",
            title = "Staggered Triangle Framing",
            summary = "Avoid a flat police-lineup row by varying heights, leans, and camera distance.",
            steps = listOf(
                "Place taller or standing friends slightly behind seated or leaning friends.",
                "Keep heads forming loose triangles rather than one straight horizontal line.",
                "Ask everyone to react to a quick prompt for genuine expressions."
            ),
            cameraAngleTip = "Use 1× wide lens centered carefully so edges don't stretch faces.",
            previewDrawable = R.drawable.photo_portrait
        ),
        PoseGuideItem(
            id = "group_pose",
            category = "Group Photography",
            title = "Layered Two-Tier Group",
            summary = "Arrange two clean rows with clear sightlines so no face is half-hidden behind a shoulder.",
            steps = listOf(
                "Check that every person can see the camera lens clearly with both eyes.",
                "Angle outer people slightly inward toward the center of the group.",
                "Shoot 3–4 frames quickly to avoid closed-eye misses."
            ),
            cameraAngleTip = "Stand slightly higher than eye level if the group is large; verify level horizon.",
            previewDrawable = R.drawable.photo_temple_travel
        ),
        PoseGuideItem(
            id = "family_pose",
            category = "Family Photography",
            title = "Warm Anchor & Connection",
            summary = "Anchor elders comfortably in the center/seated tier with family grouped naturally around.",
            steps = listOf(
                "Choose shaded open light so nobody squints into direct midday sun.",
                "Encourage gentle hand-on-shoulder or side-hug warmth.",
                "Keep clutter, bags, and bright parked cars out of the background."
            ),
            cameraAngleTip = "Use timer (3s) if you are stepping into the frame yourself.",
            previewDrawable = R.drawable.photo_landscape
        ),
        PoseGuideItem(
            id = "standing_pose",
            category = "Standing Poses",
            title = "Relaxed Weight Shift",
            summary = "Avoid locked knees or flat arms; give hands a natural anchor like a pocket or strap.",
            steps = listOf(
                "Rest weight on one hip and bend the opposite knee slightly.",
                "Keep elbows slightly away from the ribcage so silhouettes stay clean.",
                "Look slightly past the lens or toward golden rim light."
            ),
            cameraAngleTip = "Camera around chest height elongates posture naturally without distorting perspective.",
            previewDrawable = R.drawable.photo_portrait
        ),
        PoseGuideItem(
            id = "sitting_pose",
            category = "Sitting Poses",
            title = "Diagonal Edge Sit",
            summary = "Sit near the front edge of steps or a bench so posture stays tall and legs angle diagonally.",
            steps = listOf(
                "Lean forward slightly toward the camera rather than slouching backward.",
                "Angle knees 30–45° to the side instead of pointing straight at the lens.",
                "Rest forearms lightly on knees or a nearby railing."
            ),
            cameraAngleTip = "Lower the phone to seated eye level rather than shooting down from standing height.",
            previewDrawable = R.drawable.photo_hero_sunset
        ),
        PoseGuideItem(
            id = "walking_pose",
            category = "Walking Poses",
            title = "Slow Natural Stride",
            summary = "Walk slowly toward or diagonally past the camera while looking slightly ahead.",
            steps = listOf(
                "Take slower, shorter steps than normal walking speed so clothes drape cleanly.",
                "Keep natural arm swing and relaxed jaw.",
                "Shoot in bright open light so shutter speed freezes motion crisply."
            ),
            cameraAngleTip = "Position yourself 3–4 meters ahead at waist-to-chest height.",
            previewDrawable = R.drawable.photo_temple_travel
        ),
        PoseGuideItem(
            id = "candid_pose",
            category = "Candid Poses",
            title = "Action-First Storytelling",
            summary = "Capture genuine focus—adjusting a camera, sipping coffee, or admiring a scenic view.",
            steps = listOf(
                "Give the subject a real micro-activity instead of saying 'freeze'.",
                "Frame negative space in the direction the subject is looking.",
                "Tap to meter on highlights so warm ambient atmosphere stays rich."
            ),
            cameraAngleTip = "Step back slightly to include environmental context around the action.",
            previewDrawable = R.drawable.photo_food
        ),
        PoseGuideItem(
            id = "traditional_pose",
            category = "Traditional Outfits",
            title = "Heritage Drape & Architecture",
            summary = "Showcase intricate embroidery, jewelry, and drape folds alongside warm stone or festive light.",
            steps = listOf(
                "Turn slightly sideways so pleats, borders, or sleeve details catch side light.",
                "Hold a subtle gesture—adjusting a shawl, holding a brass lamp, or clasping hands calmly.",
                "Balance vibrant outfit colors against uncluttered neutral stone or soft bokeh."
            ),
            cameraAngleTip = "Full-body shots look best from waist height; close-ups work well at eye level during golden hour.",
            previewDrawable = R.drawable.photo_temple_travel
        ),
        PoseGuideItem(
            id = "outdoor_pose",
            category = "Outdoor Photography",
            title = "Backlit Rim Glow",
            summary = "Place the low sun behind a shoulder so golden light outlines hair and shoulders.",
            steps = listOf(
                "Keep the sun behind the subject's edge—not directly in their eyes.",
                "Expose for the face by tapping on the cheek, letting the sky glow warmly.",
                "Use wind or motion gently for dynamic hair or fabric."
            ),
            cameraAngleTip = "Slightly low angle captures sweeping sky and warm horizon behind.",
            previewDrawable = R.drawable.photo_hero_sunset
        ),
        PoseGuideItem(
            id = "college_pose",
            category = "College Photography",
            title = "Campus Steps & Corridors",
            summary = "Use campus colonnades, stairs, and shaded lawns for clean leading lines and group energy.",
            steps = listOf(
                "Use wide steps to seat friends across 2–3 natural height levels.",
                "Shoot along shaded archways for flattering diffused light even at midday.",
                "Include recognizable campus architecture softly in the background."
            ),
            cameraAngleTip = "Use 3×3 grid to keep columns vertical and zero horizon tilt.",
            previewDrawable = R.drawable.photo_temple_travel
        )
    )

    val sceneGuides: List<SceneGuideProfile> = listOf(
        SceneGuideProfile(
            mode = PhotographyMode.PORTRAIT,
            bestAngle = "Eye level or 5° slightly below chin for confident presence; avoid high downward distortion.",
            framing = "Leave comfortable headroom (~10%) and place eyes near the upper third line.",
            lighting = "Open shade or golden-hour side/backlighting; avoid harsh overhead noon shadows under eyes.",
            subjectDistance = "1.2–2.5 meters (use 2× optical lens if supported for natural facial proportions).",
            composition = "Clean uncluttered background with subtle color contrast against clothing.",
            recommendedSettings = "Tap face to lock AF/AE; trim exposure -0.2 EV if highlights clip.",
            previewDrawable = R.drawable.photo_portrait
        ),
        SceneGuideProfile(
            mode = PhotographyMode.LANDSCAPE,
            bestAngle = "Lower angle close to foreground rocks/plants to create depth into distant peaks.",
            framing = "Place horizon on the top third (foreground interest) or bottom third (dramatic clouds).",
            lighting = "Sunrise, sunset, or diffused storm light reveals ridge textures.",
            subjectDistance = "Near foreground within 1–2m + distant horizon at infinity.",
            composition = "Use streams, trails, or ridges as diagonal leading lines.",
            recommendedSettings = "Enable Level Indicator (0° tilt) and Grid; avoid blowing out bright sky.",
            previewDrawable = R.drawable.photo_landscape
        ),
        SceneGuideProfile(
            mode = PhotographyMode.NIGHT,
            bestAngle = "Chest/tripod height aligned symmetrically with street reflections or skyline towers.",
            framing = "Keep vertical building edges parallel to the frame sides.",
            lighting = "Blue hour (20–40 min after sunset) balances glowing windows with deep cobalt sky.",
            subjectDistance = "Wide urban vista or illuminated midground facade.",
            composition = "Use wet pavement, rivers, or puddles to double warm architectural lights.",
            recommendedSettings = "Brace phone against railing/tripod; tap bright highlights and drop EV -0.3 to -0.7.",
            previewDrawable = R.drawable.photo_night_city
        ),
        SceneGuideProfile(
            mode = PhotographyMode.MOON,
            bestAngle = "Brace elbows or mount on a tripod; keep camera steady against sky or foreground silhouette.",
            framing = "Use highest optical zoom supported by your device; avoid excessive blurry digital crop.",
            lighting = "The Moon is sunlit rock — full-auto night metering often overexposes it into a white disc.",
            subjectDistance = "Infinity focus; tap directly on the Moon disc and pull exposure slider down.",
            composition = "Frame the Moon cleanly in a dark third, or pair with silhouetted trees/temples near moonrise.",
            recommendedSettings = "Tap Moon -> drag Exposure Compensation down (-1.3 to -2.0 EV) until craters appear.",
            previewDrawable = R.drawable.photo_moon
        ),
        SceneGuideProfile(
            mode = PhotographyMode.FOOD,
            bestAngle = "45° diner perspective for layered bowls/burgers, or crisp 90° flat-lay overhead for spreads.",
            framing = "Fill 70% of the frame with hero dish; crop peripheral props intentionally at edges.",
            lighting = "Soft directional window light from the side or back (never direct on-camera flash!).",
            subjectDistance = "30–50 cm; tap focus on front-most garnish/herb texture.",
            composition = "Use warm wooden or dark slate surface, spoon/napkin diagonal leading lines.",
            recommendedSettings = "Turn Flash OFF; warm white balance slightly in Studio after capture.",
            previewDrawable = R.drawable.photo_food
        ),
        SceneGuideProfile(
            mode = PhotographyMode.TRAVEL,
            bestAngle = "Low symmetrical angle for monumental gopurams, arches, and heritage facades.",
            framing = "Include a human scale figure or doorway arch to convey grand scale.",
            lighting = "Early morning offers crisp stone texture, golden light, and minimal crowds.",
            subjectDistance = "Step back for full architectural verticals without cropping spires.",
            composition = "Center symmetrical structures or frame through outer temple colonnades.",
            recommendedSettings = "Enable 3×3 Grid + Level Indicator; inspect shadows/highlights in Studio.",
            previewDrawable = R.drawable.photo_temple_travel
        ),
        SceneGuideProfile(
            mode = PhotographyMode.NATURE,
            bestAngle = "Drop right down to flower/leaf level rather than shooting straight down from standing.",
            framing = "Isolate one crisp bloom or droplet cluster against distant dark foliage.",
            lighting = "Morning dew + soft overcast or gentle golden backlight through petals.",
            subjectDistance = "Closest clean focus distance (avoid getting closer than lens minimum focus).",
            composition = "Place primary blossom at a third intersection with clean negative space.",
            recommendedSettings = "Tap exact petal edge to focus; check sharpness indicator before moving.",
            previewDrawable = R.drawable.photo_flower_macro
        ),
        SceneGuideProfile(
            mode = PhotographyMode.WILDLIFE,
            bestAngle = "Eye-level with birds or animals for intimate connection.",
            framing = "Leave extra open space in the direction the bird/animal is facing.",
            lighting = "Soft early morning light catches feather sheen and bright catchlight in the eye.",
            subjectDistance = "Respect wildlife distance; use optical telephoto zoom where supported.",
            composition = "Watch background branches so none intersect behind the head.",
            recommendedSettings = "Use steady brace and tap focus right on the eye.",
            previewDrawable = R.drawable.photo_wildlife_bird
        )
    )

    fun buildOfflineGuidance(
        question: String,
        modeHint: PhotographyMode?,
        metrics: PhotoAnalysisMetrics?
    ): AiPhotographyGuidance {
        val qLower = question.lowercase()
        val matchedMode = modeHint ?: when {
            "moon" in qLower || "lunar" in qLower -> PhotographyMode.MOON
            "night" in qLower || "dark" in qLower || "low light" in qLower -> PhotographyMode.NIGHT
            "portrait" in qLower || "pose" in qLower || "person" in qLower || "face" in qLower -> PhotographyMode.PORTRAIT
            "food" in qLower || "dish" in qLower || "meal" in qLower -> PhotographyMode.FOOD
            "temple" in qLower || "building" in qLower || "arch" in qLower || "travel" in qLower -> PhotographyMode.TRAVEL
            "bird" in qLower || "animal" in qLower || "wildlife" in qLower -> PhotographyMode.WILDLIFE
            "flower" in qLower || "macro" in qLower || "nature" in qLower -> PhotographyMode.NATURE
            "landscape" in qLower || "mountain" in qLower || "sunset" in qLower -> PhotographyMode.LANDSCAPE
            else -> null
        }

        val profile = sceneGuides.firstOrNull { it.mode == matchedMode }
        val measuredObs = if (metrics != null) {
            "On-device analysis measured Sharpness ${metrics.sharpnessScore}/100, " +
                "Exposure balance ${metrics.exposureBalanceScore}/100, Contrast ${metrics.contrastScore}/100, " +
                "Clipped highlights ${metrics.clippedHighlightsPct.toInt()}%, and Composition balance ${metrics.compositionScore}/100."
        } else {
            "No image pixels were attached; guidance is based on your photography question and on-device scene rules."
        }

        val lightingAdvice = when {
            metrics != null && metrics.clippedHighlightsPct > 8f ->
                "Observed ${metrics.clippedHighlightsPct.toInt()}% clipped highlights. Tap bright sky/highlights and lower Exposure (-0.3 to -1.0 EV)."
            metrics != null && metrics.brightnessScore < 25 ->
                "Scene luminance is dark (${metrics.brightnessScore}/100). Brace phone steady, turn off harsh flash for landscapes, and lift shadows modestly."
            profile != null -> profile.lighting
            else -> "Prefer directional side light or soft open shade; avoid mixed harsh overhead shadows."
        }

        return AiPhotographyGuidance(
            sceneUnderstanding = measuredObs,
            recommendedCameraAngle = profile?.bestAngle
                ?: "Try eye-level for people, 45° for tabletop subjects, or a low foreground angle for wide scenes.",
            composition = profile?.composition
                ?: "Align your focal point near a Rule-of-Thirds intersection and keep the horizon level.",
            lighting = lightingAdvice,
            subjectPosition = profile?.subjectDistance
                ?: "Leave breathing room in front of where your subject is facing or moving.",
            background = "Scan frame edges for bright distractions, poles, or clutter before pressing the shutter.",
            poseSuggestions = if (matchedMode == PhotographyMode.PORTRAIT || "pose" in qLower) {
                "Angle shoulders ~35°, shift weight to the back foot, and turn chin gently toward the softest light."
            } else {
                "If people appear in frame, match their posture scale to the environment and shoot candidly."
            },
            photographyStyle = profile?.mode?.title?.let { "$it Editorial" } ?: "Clean Natural Photography",
            additionalTips = buildList {
                profile?.recommendedSettings?.let { add(it) }
                if (metrics != null && metrics.sharpnessScore < 45) {
                    add("Measured sharpness is low (${metrics.sharpnessScore}/100) — tap to focus and hold steady for 1 second.")
                }
                add("Connect to your Gemini proxy with explicit consent for semantic object & pose feedback.")
            },
            confidenceNote = "Offline Mode: Based on local pixel measurements and photography principles (cloud semantic vision was not called).",
            source = AiSource.ON_DEVICE
        )
    }
}
