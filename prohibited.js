
// =====================================
// PROHIBITED PRAYER TIMES
// =====================================

const prayerLocation = {
    city: "Shariatpur",
    country: "Bangladesh"
};


// =====================================
// GET PRAYER DATA
// =====================================

async function loadProhibitedTimes() {

    const container =
        document.getElementById("prohibitedTimes");

    try {

        container.innerText = "সময় লোড হচ্ছে...";

        const today = new Date();

        const day = String(today.getDate()).padStart(2, "0");
        const month = String(today.getMonth() + 1).padStart(2, "0");
        const year = today.getFullYear();

        const date = `${day}-${month}-${year}`;

        const url =
            `https://api.aladhan.com/v1/timingsByCity/${date}` +
            `?city=${prayerLocation.city}&country=${prayerLocation.country}` +            `&method=1&school=1`;

        const response = await fetch(url);

        if (!response.ok) {
            throw new Error("API request failed");
        }

        const result = await response.json();

        if (result.code !== 200) {
            throw new Error("Prayer data unavailable");
        }

        const times = result.data.timings;

        // Get today's date
        document.getElementById("prohibitedDate").innerText =
            today.toLocaleDateString("bn-BD", {
                weekday: "long",
                day: "numeric",
                month: "long",
                year: "numeric"
            });

        // Calculate prohibited periods
        const sunrise = makeTime(times.Sunrise);
        const dhuhr = makeTime(times.Dhuhr);
        const sunset = makeTime(times.Maghrib);

        // Approximate periods
        const sunriseEnd = new Date(
            sunrise.getTime() + 15 * 60000
        );

        const zawalStart = new Date(
            dhuhr.getTime() - 5 * 60000
        );

        const sunsetStart = new Date(
            sunset.getTime() - 15 * 60000
        );

        // Display
        container.innerHTML = `

            <div class="prayer-item" style="margin-top:15px;">

                <div class="prayer-details">

                    <span>🌅 সূর্যোদয়ের সময়</span>

                    <span>
                        ${formatTime(sunrise)} -
                        ${formatTime(sunriseEnd)}
                    </span>

                    <small>সূর্য ওঠার পর আনুমানিক ১৫ মিনিট</small>

                </div>

            </div>


            <div class="prayer-item" style="margin-top:10px;">

                <div class="prayer-details">

                    <span>☀️ জাওয়ালের সময়</span>

                    <span>
                        ${formatTime(zawalStart)} -
                        ${formatTime(dhuhr)}
                    </span>

                    <small>যোহরের আগে আনুমানিক ৫ মিনিট</small>

                </div>

            </div>


            <div class="prayer-item" style="margin-top:10px;">

                <div class="prayer-details">

                    <span>🌇 সূর্যাস্তের সময়</span>

                    <span>
                        ${formatTime(sunsetStart)} -
                        ${formatTime(sunset)}
                    </span>

                    <small>সূর্যাস্তের আগের আনুমানিক ১৫ মিনিট</small>

                </div>

            </div>

        `;

    } catch (error) {

        console.error("Prohibited Times Error:", error);

        container.innerText =
            "সময় লোড করা যায়নি। ইন্টারনেট পরীক্ষা করুন।";

    }
}


// =====================================
// TIME FUNCTIONS
// =====================================

function makeTime(time) {

    const match = time.match(/\d{1,2}:\d{2}/);

    const [hour, minute] =
        match[0].split(":").map(Number);

    const date = new Date();

    date.setHours(hour, minute, 0, 0);

    return date;
}


function formatTime(date) {

    return date.toLocaleTimeString("bn-BD", {
        hour: "2-digit",
        minute: "2-digit",
        hour12: true
    });

}


// =====================================
// START
// =====================================

loadProhibitedTimes();
