/**
 * BIỂU ĐỒ LỊCH SỬ CẢM BIẾN
 *
 * File này xử lý việc hiển thị biểu đồ theo sensor ID
 * - Đọc sensor ID từ URL params hoặc input
 * - Gọi API lấy dữ liệu lịch sử
 * - Render các biểu đồ Chart.js
 */

import { Toast } from "/js/components/toast.js";

class SensorChart {
  constructor() {
    this.chartTempHum = null;
    this.chartPh = null;
    this.chartEc = null;
    this.chartNpk = null;
    this.init();
  }

  init() {
    const urlParams = new URLSearchParams(window.location.search);
    const sensorIdFromUrl = urlParams.get("sensorId");
    if (sensorIdFromUrl) {
      document.getElementById("sensorId").value = sensorIdFromUrl;
    }

    // default range 60 ngày
    const today = new Date();
    const last60 = new Date();
    last60.setDate(today.getDate() - 60);

    document.getElementById("endDate").value = today
      .toISOString()
      .split("T")[0];
    document.getElementById("startDate").value = last60
      .toISOString()
      .split("T")[0];

    this.loadData();
  }

  async fetchHistory(start, end, sensorId) {
    try {
      const q = sensorId ? `&sensorId=${sensorId}` : "";
      const res = await fetch(
        `/api/sensors/history?start=${start}&end=${end}${q}`
      );

      if (!res.ok) {
        throw new Error(`API trả về status ${res.status}`);
      }

      const json = await res.json();

      // ⚡ tuỳ API mà map lại, ví dụ spring pageable thường trả { content: [...] }
      if (json?.data?.content) {
        return json.data.content;
      }

      if (Array.isArray(json)) {
        return json;
      }

      console.warn("Dữ liệu API không đúng format:", json);
      return [];
    } catch (error) {
      console.error("Error fetching sensor history:", error);
      Toast.error("Không thể tải dữ liệu lịch sử cảm biến!");
      return [];
    }
  }

  async loadData() {
    const start = document.getElementById("startDate").value;
    const end = document.getElementById("endDate").value;
    const sensorId = document.getElementById("sensorId").value;

    if (!start || !end) {
      Toast.error("Vui lòng chọn ngày Start và End!");
      return;
    }

    if (!sensorId) {
      Toast.error("Vui lòng nhập Sensor ID!");
      return;
    }

    const data = await this.fetchHistory(start, end, sensorId);

    if (!data || data.length === 0) {
      Toast.error("Không có dữ liệu trong khoảng thời gian này!");
      this.clearCharts();
      return;
    }

    // ⚡ THAY ĐỔI: Dùng trường "date" thay vì "recordAt" cho trục X
    const labels = data.map((d) => {
      if (d.date) {
        // Format: "2025-09-25" -> "25/09/2025"
        const [year, month, day] = d.date.split("-");
        return `${day}/${month}/${year}`;
      }
      return "-";
    });

    const soilTemp = data.map((d) => d.soilTemperature);
    const soilMoist = data.map((d) => d.soilMoisture);
    const airTemp = data.map((d) => d.airTemperature);
    const airHum = data.map((d) => d.airHumidity);
    const ph = data.map((d) => d.soilPh);
    const ec = data.map((d) => d.soilEc);
    const n = data.map((d) => d.nito);
    const p = data.map((d) => d.photpho);
    const k = data.map((d) => d.kali);
    const battery = data.map((d) => d.batteryLevel);

    this.updateKpis({
      soilTemp,
      soilMoist,
      ph,
      ec,
      n,
      p,
      k,
      airTemp,
      airHum,
      battery,
    });
    this.renderCharts({
      labels,
      soilTemp,
      soilMoist,
      airTemp,
      airHum,
      ph,
      ec,
      n,
      p,
      k,
    });
  }

  updateKpis({
    soilTemp,
    soilMoist,
    ph,
    ec,
    n,
    p,
    k,
    airTemp,
    airHum,
    battery,
  }) {
    const last = (arr) => (arr.length ? arr[arr.length - 1] : null);
    const set = (id, val, unit = "") => {
      const elem = document.getElementById(id);
      if (elem) {
        elem.innerText =
          val === null || val === undefined
            ? "-"
            : `${Number(val).toFixed(1)}${unit}`;
      }
    };

    set("kpi-soilTemp", last(soilTemp), " °C");
    set("kpi-soilMoist", last(soilMoist), " %");
    set("kpi-ph", last(ph), "");
    set("kpi-ec", last(ec), "");
    set("kpi-n", last(n), "");
    set("kpi-p", last(p), "");
    set("kpi-k", last(k), "");
    set("kpi-airTemp", last(airTemp), " °C");
    set("kpi-airHum", last(airHum), " %");
    set("kpi-battery", last(battery), " %");
  }

  renderCharts({
    labels,
    soilTemp,
    soilMoist,
    airTemp,
    airHum,
    ph,
    ec,
    n,
    p,
    k,
  }) {
    if (this.chartTempHum) this.chartTempHum.destroy();
    if (this.chartPh) this.chartPh.destroy();
    if (this.chartEc) this.chartEc.destroy();
    if (this.chartNpk) this.chartNpk.destroy();

    // giống code chart ở bản script bạn test
    this.chartTempHum = new Chart(
      document.getElementById("chart-temp-hum").getContext("2d"),
      {
        type: "line",
        data: {
          labels,
          datasets: [
            {
              label: "Nhiệt độ đất (°C)",
              data: soilTemp,
              borderColor: "#b87449",
              backgroundColor: "rgba(184,116,73,0.2)",
              fill: true,
              tension: 0.3,
            },
            {
              label: "Độ ẩm đất (%)",
              data: soilMoist,
              borderColor: "#4caf50",
              backgroundColor: "rgba(76,175,80,0.2)",
              fill: true,
              tension: 0.3,
            },
            {
              label: "Nhiệt độ KK (°C)",
              data: airTemp,
              borderColor: "#2196f3",
              backgroundColor: "rgba(33,150,243,0.2)",
              fill: true,
              tension: 0.3,
            },
            {
              label: "Độ ẩm KK (%)",
              data: airHum,
              borderColor: "#9c27b0",
              backgroundColor: "rgba(156,39,176,0.2)",
              fill: true,
              tension: 0.3,
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { position: "top" },
            title: { display: true, text: "Nhiệt độ & Độ ẩm" },
          },
        },
      }
    );

    this.chartPh = new Chart(
      document.getElementById("chart-ph").getContext("2d"),
      {
        type: "bar",
        data: {
          labels,
          datasets: [{ label: "pH", data: ph, backgroundColor: "#00bcd4" }],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { display: false },
            title: { display: true, text: "Độ pH" },
          },
        },
      }
    );

    this.chartEc = new Chart(
      document.getElementById("chart-ec").getContext("2d"),
      {
        type: "line",
        data: {
          labels,
          datasets: [
            {
              label: "EC",
              data: ec,
              borderColor: "#00897b",
              backgroundColor: "rgba(0,137,123,0.15)",
              fill: true,
              tension: 0.3,
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { position: "top" },
            title: { display: true, text: "Độ dẫn điện EC" },
          },
        },
      }
    );

    this.chartNpk = new Chart(
      document.getElementById("chart-npk").getContext("2d"),
      {
        type: "line",
        data: {
          labels,
          datasets: [
            {
              label: "N",
              data: n,
              borderColor: "#1565c0",
              backgroundColor: "rgba(21,101,192,0.15)",
              fill: true,
              tension: 0.2,
            },
            {
              label: "P",
              data: p,
              borderColor: "#d32f2f",
              backgroundColor: "rgba(211,47,47,0.15)",
              fill: true,
              tension: 0.2,
            },
            {
              label: "K",
              data: k,
              borderColor: "#f9a825",
              backgroundColor: "rgba(249,168,37,0.15)",
              fill: true,
              tension: 0.2,
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { position: "top" },
            title: { display: true, text: "Chỉ số NPK trong đất" },
          },
        },
      }
    );
  }

  clearCharts() {
    [
      "kpi-soilTemp",
      "kpi-soilMoist",
      "kpi-ph",
      "kpi-ec",
      "kpi-n",
      "kpi-p",
      "kpi-k",
      "kpi-airTemp",
      "kpi-airHum",
      "kpi-battery",
    ].forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.innerText = "-";
    });

    if (this.chartTempHum) this.chartTempHum.destroy();
    if (this.chartPh) this.chartPh.destroy();
    if (this.chartEc) this.chartEc.destroy();
    if (this.chartNpk) this.chartNpk.destroy();
  }
}

document.addEventListener("DOMContentLoaded", () => {
  window.sensorChart = new SensorChart();
});
