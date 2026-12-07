import { App } from "/js/config/app.config.js";

document.addEventListener("DOMContentLoaded", async () => {
  // ================= TRANSLATION MAP =================
  const ROLE_MAP = {
    ROLE_ADMIN: "Quản trị viên",
    ROLE_USER: "Người dùng",
    ROLE_MANAGER: "Quản lý",
  };

  const SENSOR_STATUS_MAP = {
    ONLINE: "Hoạt động",
    OFFLINE: "Ngoại tuyến",
    ERROR: "Lỗi",
  };

  const QUALITY_MAP = {
    EXCELLENT: "Xuất sắc",
    GOOD: "Tốt",
    FAIR: "Trung bình",
    POOR: "Kém",
  };

  const BATTERY_LABELS = {
    critical: "Nguy hiểm (<20%)",
    low: "Thấp (20-50%)",
    medium: "Trung bình (51-80%)",
    good: "Tốt (>80%)",
  };

  // ================= COMMON CHART CONFIG =================
  const commonChartConfig = {
    fontFamily: "inherit",
    toolbar: { show: false },
  };

  const commonLegendConfig = {
    position: "bottom",
    fontSize: "14px",
    fontWeight: 500,
    markers: { radius: 12 },
    offsetY: 8,
  };

  const commonDataLabelsConfig = {
    enabled: true,
    style: { fontSize: "14px", fontWeight: 600 },
  };

  const gridConfig = {
    borderColor: "#e0c9a8",
    strokeDashArray: 4,
  };

  const axisLabelStyle = {
    fontSize: "11px",
    fontWeight: 500,
    colors: "#5a4633",
  };

  // ================= FETCH SUMMARY =================
  try {
    const summary = await App.api.get("/dashboard/summary");
    if (summary?.data) {
      document.getElementById("summaryUsers").textContent =
        summary.data.totalUsers || 0;
      document.getElementById("summaryDomains").textContent =
        summary.data.totalDomains || 0;
      document.getElementById("summarySensors").textContent =
        summary.data.totalSensors || 0;
    }
  } catch (e) {
    console.error("Error fetching summary:", e);
    document.getElementById("summaryUsers").textContent = "0";
    document.getElementById("summaryDomains").textContent = "0";
    document.getElementById("summarySensors").textContent = "0";
  }

  // ================= HELPER FUNCTION =================
  const fetchAndDrawApex = async (url, selector, renderFn) => {
    try {
      const res = await App.api.get(url);
      if (res?.data) {
        renderFn(res.data, selector);
      }
    } catch (e) {
      console.error(`Error fetching ${url}:`, e);
      const container = document.querySelector(selector);
      if (container) {
        container.innerHTML =
          '<div style="text-align: center; padding: 40px; color: #999; font-size: 14px;">Không thể tải dữ liệu</div>';
      }
    }
  };

  // ================= CHART 1: SOIL METRICS (GROUPED BAR) =================
  fetchAndDrawApex(
    "/dashboard/soil/avg-metrics",
    "#chartSoilMetrics",
    (data) => {
      const options = {
        series: [
          { name: "pH trung bình", data: data.map((d) => d.avgPH || 0) },
          { name: "Độ ẩm TB (%)", data: data.map((d) => d.avgMoisture || 0) },
          {
            name: "Nhiệt độ TB (°C)",
            data: data.map((d) => d.avgTemperature || 0),
          },
        ],
        chart: { type: "bar", height: 380, ...commonChartConfig },
        plotOptions: {
          bar: {
            horizontal: false,
            columnWidth: "65%",
            borderRadius: 8,
            dataLabels: { position: "top" },
          },
        },
        dataLabels: { enabled: false },
        colors: ["#4ca26b", "#4ea1f2", "#e0a978"],
        xaxis: {
          categories: data.map((d) => d.soilType),
          labels: { style: axisLabelStyle },
        },
        yaxis: {
          labels: { style: axisLabelStyle },
        },
        legend: {
          position: "top",
          horizontalAlign: "center",
          fontSize: "14px",
          fontWeight: 500,
          offsetY: 0,
        },
        grid: gridConfig,
        tooltip: {
          y: { formatter: (val) => val.toFixed(2) },
        },
      };
      new ApexCharts(
        document.querySelector("#chartSoilMetrics"),
        options
      ).render();
    }
  );

  // ================= CHART 2: SOIL QUALITY (PIE) =================
  fetchAndDrawApex(
    "/dashboard/soil/quality-distribution",
    "#chartSoilQuality",
    (data) => {
      const series = data.map((d) => d.count);
      const labels = data.map((d) => QUALITY_MAP[d.quality] || d.quality);

      const options = {
        series: series,
        chart: { type: "pie", height: 300, ...commonChartConfig },
        labels: labels,
        colors: ["#4ca26b", "#73c794", "#e0a978", "#d45539"],
        legend: commonLegendConfig,
        dataLabels: commonDataLabelsConfig,
        responsive: [
          {
            breakpoint: 480,
            options: {
              chart: { height: 280 },
              legend: { position: "bottom", fontSize: "12px" },
            },
          },
        ],
      };
      new ApexCharts(
        document.querySelector("#chartSoilQuality"),
        options
      ).render();
    }
  );

  // ================= CHART 3: SENSOR STATUS (PIE) =================
  fetchAndDrawApex(
    "/dashboard/sensors/status",
    "#chartSensorStatus",
    (data) => {
      const labels = Object.keys(data).map(
        (key) => SENSOR_STATUS_MAP[key.toUpperCase()] || key
      );
      const values = Object.values(data);

      const options = {
        series: values,
        chart: { type: "pie", height: 300, ...commonChartConfig },
        labels: labels,
        colors: ["#4ca26b", "#e0a978", "#d45539"],
        legend: commonLegendConfig,
        dataLabels: commonDataLabelsConfig,
        responsive: [
          {
            breakpoint: 480,
            options: {
              chart: { height: 280 },
              legend: { position: "bottom", fontSize: "12px" },
            },
          },
        ],
      };
      new ApexCharts(
        document.querySelector("#chartSensorStatus"),
        options
      ).render();
    }
  );

  // ================= CHART 4: USER ROLE (PIE) =================
  fetchAndDrawApex("/dashboard/users/role", "#chartUserRole", (data) => {
      const loggedUser = JSON.parse(localStorage.getItem("loggedUserIotLand"));
        if (loggedUser?.roleName === "ROLE_USER") {
            const card = document.getElementById("cardUserRole");
                if (card) {
                    card.remove(); // xoá hẳn khỏi DOM
                }
                // Chỉnh layout từ 3 cột → 2 cột
                const row = document.getElementById("rowCharts");
                if (row) {
                    row.style.gridTemplateColumns = "repeat(2, 1fr)";
                }
            }
    const options = {
      series: data.map((d) => d.count),
      chart: { type: "pie", height: 300, ...commonChartConfig },
      labels: data.map((d) => ROLE_MAP[d.role] || d.role),
      colors: ["#4ca26b", "#d49a6a", "#4ea1f2"],
      legend: commonLegendConfig,
      dataLabels: commonDataLabelsConfig,
      responsive: [
        {
          breakpoint: 480,
          options: {
            chart: { height: 280 },
            legend: { position: "bottom", fontSize: "12px" },
          },
        },
      ],
    };
    new ApexCharts(document.querySelector("#chartUserRole"), options).render();
  });

  // ================= CHART 5: TOP DOMAINS (HORIZONTAL BAR) =================
  fetchAndDrawApex(
    "/dashboard/domains/top-by-area",
    "#chartTopDomains",
    (data) => {
      const options = {
        series: [
          { name: "Diện tích (m²)", data: data.map((d) => d.totalArea) },
        ],
        chart: { type: "bar", height: 340, ...commonChartConfig },
        plotOptions: {
          bar: {
            horizontal: true,
            borderRadius: 8,
            dataLabels: { position: "center" },
          },
        },
        dataLabels: {
          enabled: true,
          offsetX: 0,
          style: { fontSize: "12px", fontWeight: 600, colors: ["#fff"] },
          formatter: (val) => val.toLocaleString("vi-VN"),
        },
        colors: ["#4ca26b"],
        xaxis: {
          categories: data.map((d) => d.domainName),
          labels: {
            style: axisLabelStyle,
            formatter: (val) => val.toLocaleString("vi-VN"),
          },
        },
        yaxis: {
          labels: { style: axisLabelStyle },
        },
        grid: gridConfig,
        tooltip: {
          y: { formatter: (val) => val.toLocaleString("vi-VN") + " m²" },
        },
      };
      new ApexCharts(
        document.querySelector("#chartTopDomains"),
        options
      ).render();
    }
  );
/*
  // ================= CHART 6: BATTERY DISTRIBUTION (DONUT) =================
  fetchAndDrawApex(
    "/dashboard/battery/distribution",
    "#chartBatteryDistribution",
    (data) => {
      const series = [
        data.critical || 0,
        data.low || 0,
        data.medium || 0,
        data.good || 0,
      ];
      const labels = Object.keys(BATTERY_LABELS).map(
        (key) => BATTERY_LABELS[key]
      );

      const options = {
        series: series,
        chart: { type: "donut", height: 340, ...commonChartConfig },
        labels: labels,
        colors: ["#d45539", "#e0a978", "#d49a6a", "#4ca26b"],
        legend: commonLegendConfig,
        dataLabels: commonDataLabelsConfig,
        plotOptions: {
          pie: {
            donut: {
              size: "65%",
              labels: {
                show: true,
                total: {
                  show: true,
                  label: "Tổng cảm biến",
                  fontSize: "14px",
                  fontWeight: 600,
                  color: "#5a4633",
                },
              },
            },
          },
        },
        responsive: [
          {
            breakpoint: 480,
            options: {
              chart: { height: 280 },
              legend: { position: "bottom", fontSize: "12px" },
            },
          },
        ],
      };
      new ApexCharts(
        document.querySelector("#chartBatteryDistribution"),
        options
      ).render();
    }
  );*/
// ================= CHART 6: BATTERY DISTRIBUTION (BAR WITH COLORS) =================
  fetchAndDrawApex(
    "/dashboard/battery/distribution",
    "#chartBatteryDistribution",
    (data) => {

    const labels = Object.keys(BATTERY_LABELS).map(
      (key) => BATTERY_LABELS[key]
    );

    const seriesData = [
      data.critical || 0,   // Nguy hiểm
      data.low || 0,        // Thấp
      data.medium || 0,     // Trung bình
      data.good || 0        // Tốt
    ];

    // Màu theo từng mức pin
    const colors = [
      "#d45539", // Nguy hiểm - đỏ
      "#e0a978", // Thấp - cam
      "#d49a6a", // Trung bình - vàng nâu
      "#4ca26b", // Tốt - xanh
    ];

    const options = {
      series: [{
        name: "Số cảm biến",
        data: seriesData
      }],

      chart: {
        type: "bar",
        height: 340,
        ...commonChartConfig,
      },

      plotOptions: {
        bar: {
          horizontal: true,
          borderRadius: 8,
          distributed: true, // Cho phép mỗi bar có màu riêng
          dataLabels: { position: "center" },
        },
      },

      colors: colors, // Áp màu theo từng index

      dataLabels: {
        enabled: true,
        style: {
          fontSize: "12px",
          fontWeight: 600,
          colors: ["#fff"],
        },
        formatter: (val) => val.toLocaleString("vi-VN"),
      },

      xaxis: {
        categories: labels,
        labels: {
          style: axisLabelStyle,
          formatter: (val) => val.toLocaleString("vi-VN"),
        },
      },

      yaxis: {
        labels: { style: axisLabelStyle },
      },

      grid: gridConfig,

      tooltip: {
        y: {
          formatter: (val) => val.toLocaleString("vi-VN") + " cảm biến",
        },
      },
    };

    new ApexCharts(
      document.querySelector("#chartBatteryDistribution"),
      options
    ).render();
  }
  );

  // ================= CHART 7: SOIL TYPE BY AREA (HORIZONTAL BAR) =================
  fetchAndDrawApex("/dashboard/plots/soil-type", "#chartSoilType", (data) => {
    const options = {
      series: [{ name: "Diện tích (m²)", data: data.map((d) => d.area) }],
      chart: { type: "bar", height: 340, ...commonChartConfig },
      plotOptions: {
        bar: {
          horizontal: true,
          borderRadius: 8,
          dataLabels: { position: "center" },
        },
      },
      dataLabels: {
        enabled: true,
        offsetX: 0,
        style: { fontSize: "12px", fontWeight: 600, colors: ["#fff"] },
        formatter: (val) => val.toLocaleString("vi-VN"),
      },
      colors: ["#d49a6a"],
      xaxis: {
        categories: data.map((d) => d.soilType),
        labels: {
          style: axisLabelStyle,
          formatter: (val) => val.toLocaleString("vi-VN"),
        },
      },
      yaxis: {
        labels: { style: axisLabelStyle },
      },
      grid: gridConfig,
      tooltip: {
        y: { formatter: (val) => val.toLocaleString("vi-VN") + " m²" },
      },
    };
    new ApexCharts(document.querySelector("#chartSoilType"), options).render();
  });

  // ================= CHART 8: TOP USERS (HORIZONTAL BAR) =================
  fetchAndDrawApex(
    "/dashboard/users/top-by-sensors",
    "#chartTopUsers",
    (data) => {
      const options = {
        series: [{ name: "Số cảm biến", data: data.map((d) => d.sensorCount) }],
        chart: { type: "bar", height: 340, ...commonChartConfig },
        plotOptions: {
          bar: {
            horizontal: true,
            borderRadius: 8,
            dataLabels: { position: "center" },
          },
        },
        dataLabels: {
          enabled: true,
          offsetX: 0,
          style: { fontSize: "12px", fontWeight: 600, colors: ["#fff"] },
        },
        colors: ["#4ea1f2"],
        xaxis: {
          categories: data.map((d) => d.fullName || d.username),
          labels: { style: axisLabelStyle },
        },
        yaxis: {
          labels: { style: axisLabelStyle },
        },
        grid: gridConfig,
        tooltip: {
          y: { formatter: (val) => val + " cảm biến" },
        },
      };
      new ApexCharts(
        document.querySelector("#chartTopUsers"),
        options
      ).render();
    }
  );

  // ================= CHART 9: USER MONTHLY (LINE) =================
  fetchAndDrawApex("/dashboard/users/monthly", "#chartUserMonthly", (data) => {
    const options = {
      series: [{ name: "Người dùng mới", data: data.map((d) => d.count) }],
      chart: { type: "line", height: 260, ...commonChartConfig },
      stroke: { curve: "smooth", width: 3 },
      markers: {
        size: 6,
        colors: ["#4ca26b"],
        strokeWidth: 2,
        strokeColors: "#fff",
        hover: { size: 8 },
      },
      colors: ["#4ca26b"],
      xaxis: {
        categories: data.map((d) => d.month),
        labels: { style: axisLabelStyle },
      },
      yaxis: {
        labels: { style: axisLabelStyle },
      },
      grid: gridConfig,
      tooltip: {
        y: { formatter: (val) => val + " người dùng" },
      },
    };
    new ApexCharts(
      document.querySelector("#chartUserMonthly"),
      options
    ).render();
  });

  // ================= CHART 10: DOMAIN MONTHLY (LINE) =================
  fetchAndDrawApex(
    "/dashboard/domains/monthly",
    "#chartDomainMonthly",
    (data) => {
      const options = {
        series: [{ name: "Miền Trồng", data: data.map((d) => d.count) }],
        chart: { type: "line", height: 260, ...commonChartConfig },
        stroke: { curve: "smooth", width: 3 },
        markers: {
          size: 6,
          colors: ["#d49a6a"],
          strokeWidth: 2,
          strokeColors: "#fff",
          hover: { size: 8 },
        },
        colors: ["#d49a6a"],
        xaxis: {
          categories: data.map((d) => d.month),
          labels: { style: axisLabelStyle },
        },
        yaxis: {
          labels: { style: axisLabelStyle },
        },
        grid: gridConfig,
        tooltip: {
          y: { formatter: (val) => val + " miền đất" },
        },
      };
      new ApexCharts(
        document.querySelector("#chartDomainMonthly"),
        options
      ).render();
    }
  );

  // ================= CHART 11: SENSOR MONTHLY (LINE) =================
  fetchAndDrawApex(
    "/dashboard/sensors/monthly",
    "#chartSensorMonthly",
    (data) => {
      const options = {
        series: [{ name: "Cảm biến mới", data: data.map((d) => d.count) }],
        chart: { type: "line", height: 260, ...commonChartConfig },
        stroke: { curve: "smooth", width: 3 },
        markers: {
          size: 6,
          colors: ["#4ea1f2"],
          strokeWidth: 2,
          strokeColors: "#fff",
          hover: { size: 8 },
        },
        colors: ["#4ea1f2"],
        xaxis: {
          categories: data.map((d) => d.month),
          labels: { style: axisLabelStyle },
        },
        yaxis: {
          labels: { style: axisLabelStyle },
        },
        grid: gridConfig,
        tooltip: {
          y: { formatter: (val) => val + " cảm biến" },
        },
      };
      new ApexCharts(
        document.querySelector("#chartSensorMonthly"),
        options
      ).render();
    }
  );
});
