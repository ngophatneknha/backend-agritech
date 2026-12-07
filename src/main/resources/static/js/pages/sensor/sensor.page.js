/**
 * QUẢN LÝ SENSORS
 * File này xử lý toàn bộ chức năng CRUD cho sensors
 * Components:
 * - DetailPanel: Panel chi tiết để edit
 * - CustomTable: Bảng dữ liệu với phân trang
 * - CustomModal: Modal để tạo mới
 * - Toast: Thông báo popup
 * - SearchInput: Tìm kiếm nâng cao
 * - SensorChartComponent: Biểu đồ cảm biến
 */

import { DetailPanel } from "/js/components/detail.panel.js";
import { CustomTable } from "/js/components/table.js";
import { App } from "/js/config/app.config.js";
import { CustomModal } from "/js/components/modal.js";
import { ConfirmModal } from "/js/components/confirm.modal.js";
import { Toast } from "/js/components/toast.js";
import { SearchInput } from "/js/components/search.input.js";
import { SensorChartComponent } from "/js/components/sensor-chart.component.js";

let currentFilters = {};
const SENSOR_METRICS = [
  { label: "Độ ẩm đất", valueKey: "soilMoisture", thresholdMinKey: "thresholdSoilMoistureMin", thresholdMaxKey: "thresholdSoilMoistureMax", unit: "%", step: "0.01" },
  { label: "Nhiệt độ đất", valueKey: "soilTemperature", thresholdMinKey: "thresholdSoilTemperatureMin", thresholdMaxKey: "thresholdSoilTemperatureMax", unit: "°C", step: "0.01" },
  { label: "pH", valueKey: "soilPh", thresholdMinKey: "thresholdSoilPhMin", thresholdMaxKey: "thresholdSoilPhMax", unit: "", step: "0.01" },
  { label: "EC", valueKey: "soilEc", thresholdMinKey: "thresholdSoilEcMin", thresholdMaxKey: "thresholdSoilEcMax", unit: "dS/m", step: "0.01" },
  { label: "Nitơ (N)", valueKey: "nito", thresholdMinKey: "thresholdNitoMin", thresholdMaxKey: "thresholdNitoMax", unit: "mg/kg", step: "0.001" },
  { label: "Phốt pho (P)", valueKey: "photpho", thresholdMinKey: "thresholdPhotphoMin", thresholdMaxKey: "thresholdPhotphoMax", unit: "mg/kg", step: "0.001" },
  { label: "Kali (K)", valueKey: "kali", thresholdMinKey: "thresholdKaliMin", thresholdMaxKey: "thresholdKaliMax", unit: "mg/kg", step: "0.001" },
  { label: "Mức pin", valueKey: "batteryLevel", thresholdMinKey: "thresholdBatteryLevelMin", thresholdMaxKey: "thresholdBatteryLevelMax", unit: "%", step: "1" },
  { label: "Nhiệt độ KK", valueKey: "airTemperature", thresholdMinKey: "thresholdAirTemperatureMin", thresholdMaxKey: "thresholdAirTemperatureMax", unit: "°C", step: "0.01" },
  { label: "Độ ẩm KK", valueKey: "airHumidity", thresholdMinKey: "thresholdAirHumidityMin", thresholdMaxKey: "thresholdAirHumidityMax", unit: "%", step: "0.01" },
];

// Utility Functions
const Utils = {
  metric(label, value, thresholdHtml = "") {
    return `
      <div class="col">
        <div class="p-3 rounded-3 border" style="background:#f9f5f1">
          <div class="text-uppercase small mb-1" style="color:#7a6a58">${label}</div>
          <div class="fw-semibold">${value}</div>
          ${thresholdHtml}
        </div>
      </div>`;
  },

  safeNum(v) {
    return v == null || v === "" ? "-" : v;
  },

  getQualityText(quality) {
    const qualityMap = { GOOD: "Tốt", WARNING: "Cảnh báo", BAD: "Kém" };
    return qualityMap[quality] || quality || "-";
  },

  isNumber(v) {
    return v !== null && v !== undefined && v !== "" && !Number.isNaN(Number(v));
  },

  formatNumber(v) {
    if (!this.isNumber(v)) return "-";
    return Number(v).toLocaleString("vi-VN", { maximumFractionDigits: 3 });
  },

  thresholdMessage(value, thresholdMin, thresholdMax, unit = "") {
    if (!this.isNumber(value) || (!this.isNumber(thresholdMin) && !this.isNumber(thresholdMax))) return "";

    const current = Number(value);
    const min = this.isNumber(thresholdMin) ? Number(thresholdMin) : null;
    const max = this.isNumber(thresholdMax) ? Number(thresholdMax) : null;
    const suffix = unit ? ` ${unit}` : "";

    if (max !== null && current > max) {
      const text = `${this.formatNumber(current)}/${this.formatNumber(max)}${suffix}`;
      return `<div class="threshold-message threshold-over">vượt ngưỡng: ${text}</div>`;
    }
    if (min !== null && current < min) {
      const text = `${this.formatNumber(current)}/${this.formatNumber(min)}${suffix}`;
      return `<div class="threshold-message threshold-under">dưới ngưỡng: ${text}</div>`;
    }

    const stableLimit = max ?? min;
    const text = `${this.formatNumber(current)}/${this.formatNumber(stableLimit)}${suffix}`;
    return `<div class="threshold-message threshold-stable">ổn định: ${text}</div>`;
  },

  metricWithThreshold(history, metric) {
    const value = history?.[metric.valueKey];
    const displayUnit = metric.unit ? ` ${metric.unit}` : "";
    return this.metric(
      metric.label,
      `${this.safeNum(value)}${displayUnit}`,
      this.thresholdMessage(
        value,
        history?.[metric.thresholdMinKey],
        history?.[metric.thresholdMaxKey],
        metric.unit,
      ),
    );
  },

  thresholdFormFields(sensor = {}) {
    return SENSOR_METRICS.map(
      (metric) => `
        <div class="col-md-6 col-lg-3">
          <label class="form-label">${metric.label} min</label>
          <input
            type="number"
            step="${metric.step}"
            name="${metric.thresholdMinKey}"
            class="form-control"
            value="${sensor?.[metric.thresholdMinKey] ?? ""}"
          >
        </div>
        <div class="col-md-6 col-lg-3">
          <label class="form-label">${metric.label} max</label>
          <input
            type="number"
            step="${metric.step}"
            name="${metric.thresholdMaxKey}"
            class="form-control"
            value="${sensor?.[metric.thresholdMaxKey] ?? ""}"
          >
        </div>`,
    ).join("");
  },

  extractThresholdPayload(formData) {
    const payload = {};
    SENSOR_METRICS.forEach((metric) => {
      [metric.thresholdMinKey, metric.thresholdMaxKey].forEach((key) => {
        const raw = formData[key];
        payload[key] = raw === "" || raw == null ? null : Number(raw);
        delete formData[key];
      });
    });
    return payload;
  },
};

// Table Configuration
const tableConfig = {
  columns: [
    {
      key: "sensor.sensorCode",
      label: "Mã cảm biến",
      render: (v, row) => row.sensor?.sensorCode || "-",
    },
    {
      key: "landPlot.codeIotLandplot",
      label: "Mã lô đất",
      render: (v, row) => row.landPlot?.codeIotLandplot || "-",
    },
    {
      key: "domain.codeIotDomain",
      label: "Mã Vùng trồng",
      render: (v, row) => row.domain?.codeIotDomain || "-",
    },
    {
      key: "user.userPhone",
      label: "Số điện thoại",
      render: (v, row) => row.user?.phoneNumber || "-",
    },
    {
      key: "sensor.installDate",
      label: "Ngày lắp đặt",
      render: (v, row) =>
        row.sensor?.installDate
          ? new Date(row.sensor.installDate).toLocaleDateString("vi-VN")
          : "N/A",
    },
    {
      key: "sensor.status",
      label: "Trạng thái",
      render: (v, row) => {
        const active =
          row.sensor?.status === true || row.sensor?.status === "ACTIVE";
        return active
          ? `<span style="color:#087443;background:#d8f5e0" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Hoạt động</span>`
          : `<span style="color:#8a0033;background:#fde2e7" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Ngừng hoạt động</span>`;
      },
    },
    {
      key: "actions",
      label: "Thao tác",
      render: (v, row) => {
        const payload = encodeURIComponent(JSON.stringify(row));
        return `
          <div class="d-flex gap-2 align-items-center" role="group">
            <button type="button" class="btn btn-detail btn-view-detail" data-row="${payload}" title="Xem chi tiết">
              <i class="bi bi-eye"></i>
            </button>
            <button type="button" class="btn btn-delete btn-delete-sensor" data-row="${payload}" title="Xóa cảm biến">
              <i class="bi bi-trash"></i>
            </button>
          </div>`;
      },
    },
    {
      key: "thresholds",
      label: "Ngưỡng",
      render: (v, row) => {
        const payload = encodeURIComponent(JSON.stringify(row.sensor || {}));
        return `
          <button type="button" class="btn btn-edit-threshold" data-sensor="${payload}" title="Cập nhật ngưỡng">
            <i class="bi bi-sliders"></i>
          </button>`;
      },
    },
  ],

  async fetchData(page, size) {
    try {
      const params = new URLSearchParams({
        page,
        size,
        ...currentFilters,
      }).toString();
      const url = `${App.API.SENSORS.WITH_DETAILS()}?${params}`;
      console.log("Fetching URL:", url);

      const res = await App.api.get(url);
      return res.data?.success && res.data.data
        ? {
            content: res.data.data.content,
            totalElements: res.data.data.totalElements,
          }
        : { content: [], totalElements: 0 };
    } catch (error) {
      console.error("Error fetching sensors:", error);
      Toast.error("Không thể tải dữ liệu cảm biến từ BA");
      return { content: [], totalElements: 0 };
    }
  },
};

// Sensor Detail Handlers
const SensorDetail = {
  currentActiveTab: "tech", // Khởi tạo mặc định ở đây

  openThresholdModal(sensorModal, table, sensor) {
    const formHtml = `
      <form id="thresholdSensorForm">
        <div class="row g-3">
          ${Utils.thresholdFormFields(sensor)}
        </div>
        <div class="d-flex justify-content-end mt-3">
          <button type="button" class="btn btn-secondary me-2" data-bs-dismiss="modal">Hủy</button>
          <button type="submit" class="btn btn-primary">Lưu ngưỡng</button>
        </div>
      </form>`;

    sensorModal.open({
      title: `Cập nhật ngưỡng: ${sensor?.sensorCode || ""}`,
      body: formHtml,
    });

    document.getElementById("thresholdSensorForm").onsubmit = async (e) => {
      e.preventDefault();
      const data = Object.fromEntries(new FormData(e.target).entries());
      const thresholdPayload = Utils.extractThresholdPayload(data);

      try {
        await App.api.put(
          App.API.SENSORS.THRESHOLDS(sensor.sensorId),
          thresholdPayload,
        );
        Toast.success("Cập nhật ngưỡng thành công!");
        sensorModal.close();
        sensorModal.clearContent();
        table.loadData();
      } catch (error) {
        Toast.error(error?.response?.data?.message || "Không thể cập nhật ngưỡng!");
        console.error(error);
      }
    };
  },

  async openSensorDetail(detailPanel, sensor) {
    try {
      const res = await App.api.get(
        `/sensor-history?sensorId=${sensor.sensorId}&page=1&size=10&sortOrder=DESC`,
      );
      if (!res?.data?.success || !res?.data?.data?.content?.length) {
        Toast.error("Không có dữ liệu lịch sử cho cảm biến này");
        return;
      }

      const histories = res.data.data.content;
      const listHtml = `
        <div class="mb-3">
          <h6>Mã cảm biến: ${sensor.sensorCode}</h6>
          <div class="table-wrapper">
            <table class="custom-table">
              <thead>
                <tr>
                  <th>Ghi nhận</th>
                  <th>Chất lượng</th>
                  <th>Độ ẩm</th>
                  <th>Nhiệt độ</th>
                  <th>pH</th>
                  <th>Pin</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                ${histories
                  .map(
                    (h) => `
                  <tr>
                    <td>${h.recordAt || "-"}</td>
                    <td>${Utils.getQualityText(h.quality)}</td>
                    <td>${Utils.safeNum(h.soilMoisture)}</td>
                    <td>${Utils.safeNum(h.soilTemperature)}</td>
                    <td>${Utils.safeNum(h.soilPh)}</td>
                    <td>${Utils.safeNum(h.batteryLevel)}</td>
                    <td>
                      <button 
                        class="btn btn-sm btnViewHistoryDetail d-flex align-items-center" 
                        style="width:22px; height:22px; border-radius:50%; background-color:orange; color:white; border:none;"
                        data-id="${h.sensorHistoryId}"
                      >!</button>
                    </td>
                  </tr>`,
                  )
                  .join("")}
              </tbody>
            </table>
          </div>
        </div>`;

      const panel1 = detailPanel.setContent({
        header: "Lịch sử cảm biến",
        body: listHtml,
      });

      this.attachHistoryDetailEvents(detailPanel, panel1, histories);
    } catch (err) {
      console.error(err);
      Toast.error("Không lấy được dữ liệu lịch sử cảm biến");
    }
  },

  attachHistoryDetailEvents(detailPanel, panel1, histories) {
    panel1.querySelectorAll(".btnViewHistoryDetail").forEach((btn) => {
      btn.onclick = () =>
        this.showHistoryDetail(detailPanel, histories, btn.dataset.id);
    });
  },

  showHistoryDetail(detailPanel, histories, historyId) {
    if (detailPanel.panels.length > 1) {
      detailPanel.closeLast();
    }
    const history = histories.find((h) => h.sensorHistoryId == historyId);
    if (!history) return;

    const currentActiveTab = this.currentActiveTab; // Sử dụng tab state đã lưu

    const detailHtml = `
      <div class="mb-3">
        <div>
          <div class="d-flex justify-content-between">
            <div>
              <h6>Mã lịch sử: ${history.sensorHistoryId}</h6>
              <div class="text-muted">Cảm biến ${history.sensorId} • Lô đất ${
                history.landPlotId
              } • Miền ${history.domainId}</div>
              <div class="text-muted">Ghi nhận lúc: ${
                history.recordAt || "-"
              }</div>
            </div>
          </div>
        </div>
      </div>
      <ul class="nav nav-tabs mb-3" role="tablist">
        <li class="nav-item" role="presentation">
          <button class="nav-link ${
            currentActiveTab === "tech" ? "active" : ""
          }" 
                  data-bs-toggle="tab" data-bs-target="#tab-tech-${
                    history.sensorHistoryId
                  }" 
                  type="button" role="tab" data-tab-type="tech">Thông số kỹ thuật</button>
        </li>
        <li class="nav-item" role="presentation">
          <button class="nav-link ${
            currentActiveTab === "meta" ? "active" : ""
          }" 
                  data-bs-toggle="tab" data-bs-target="#tab-meta-${
                    history.sensorHistoryId
                  }" 
                  type="button" role="tab" data-tab-type="meta">Thông tin khác</button>
        </li>
        <li class="nav-item" role="presentation">
          <button class="nav-link ${
            currentActiveTab === "chart" ? "active" : ""
          }" 
                  data-bs-toggle="tab" data-bs-target="#tab-chart-${
                    history.sensorHistoryId
                  }" 
                  type="button" role="tab" id="tab-chart-btn-${
                    history.sensorHistoryId
                  }" 
                  data-tab-type="chart">Biểu đồ</button>
        </li>
      </ul>
      <div class="tab-content">
        <div id="tab-tech-${history.sensorHistoryId}" class="tab-pane fade ${
          currentActiveTab === "tech" ? "show active" : ""
        }" role="tabpanel">
          <div class="row row-cols-2 row-cols-md-3 g-3">
            ${Utils.metric("Độ ẩm", `${Utils.safeNum(history.soilMoisture)} %`)}
            ${Utils.metric(
              "Nhiệt độ",
              `${Utils.safeNum(history.soilTemperature)} °C`,
            )}
            ${Utils.metric("pH", `${Utils.safeNum(history.soilPh)}`)}
            ${Utils.metric("EC", `${Utils.safeNum(history.soilEc)} dS/m`)}
            ${Utils.metric("Nitơ (N)", `${Utils.safeNum(history.nito)} mg/kg`)}
            ${Utils.metric(
              "Phốt pho (P)",
              `${Utils.safeNum(history.photpho)} mg/kg`,
            )}
            ${Utils.metric("Kali (K)", `${Utils.safeNum(history.kali)} mg/kg`)}
            ${Utils.metric(
              "Mức pin",
              `${Utils.safeNum(history.batteryLevel)} %`,
            )}
            ${Utils.metric(
              "Nhiệt độ KK",
              `${Utils.safeNum(history.airTemperature)} °C`,
            )}
            ${Utils.metric(
              "Độ ẩm KK",
              `${Utils.safeNum(history.airHumidity)} %`,
            )}
          </div>
          <div class="threshold-summary mt-3">
            ${
              SENSOR_METRICS.map((metric) => {
                const message = Utils.thresholdMessage(history?.[metric.valueKey], history?.[metric.thresholdMinKey], history?.[metric.thresholdMaxKey], metric.unit);
                return message ? `<div class="threshold-summary-item"><span class="threshold-label">${metric.label}</span>${message}</div>` : "";
              }).filter(Boolean).join("") || `<span class="text-muted small">Chưa cấu hình ngưỡng</span>`
            }
          </div>
        </div>
        <div id="tab-meta-${history.sensorHistoryId}" class="tab-pane fade ${
          currentActiveTab === "meta" ? "show active" : ""
        }" role="tabpanel">
          <div class="row row-cols-2 g-3">
            ${Utils.metric(
              "Chất lượng",
              `${Utils.getQualityText(history.quality)}`,
            )}
            ${Utils.metric("Ngày tạo", `${history.createdAt || "-"}`)}
            ${Utils.metric("Người tạo", `${history.createdBy || "-"}`)}
            ${Utils.metric("Ngày cập nhật", `${history.updatedAt || "-"}`)}
            ${Utils.metric("Người cập nhật", `${history.updatedBy || "-"}`)}
          </div>
        </div>
        <div id="tab-chart-${history.sensorHistoryId}" class="tab-pane fade ${
          currentActiveTab === "chart" ? "show active" : ""
        }" role="tabpanel">
          <div id="sensor-chart-container-${history.sensorHistoryId}"></div>
        </div>
      </div>`;

    const panel2 = detailPanel.open({
      header: `Chi tiết lịch sử`,
      body: detailHtml,
    });
    panel2.dataset.type = "sensorHistoryDetail";

    // Tab switching - cập nhật state khi user chuyển tab
    let chartComponent = null;
    panel2.querySelectorAll('[data-bs-toggle="tab"]').forEach((tabBtn) => {
      tabBtn.addEventListener("shown.bs.tab", (e) => {
        this.currentActiveTab = e.target.dataset.tabType; // Lưu tab state vào object
        console.log("Tab changed to:", this.currentActiveTab);
      });
    });

    const chartModal = new CustomModal({
      modalId: "chartModal",
      contentId: "chartModalContent",
      width: "90vw",
    });

    // Chart lazy loading
    const chartTabBtn = document.getElementById(
      `tab-chart-btn-${history.sensorHistoryId}`,
    );
    if (currentActiveTab === "chart") {
      chartComponent = new SensorChartComponent(
        `sensor-chart-container-${history.sensorHistoryId}`,
        history.sensorId,
        chartModal,
      );
      chartComponent.render();
    }

    chartTabBtn.addEventListener("shown.bs.tab", async () => {
      if (!chartComponent) {
        chartComponent = new SensorChartComponent(
          `sensor-chart-container-${history.sensorHistoryId}`,
          history.sensorId,
          chartModal,
        );
        await chartComponent.render();
      }
    });

    // Cleanup
    const originalClose = detailPanel.close.bind(detailPanel);
    detailPanel.close = function (panel) {
      if (panel === panel2 && chartComponent) {
        chartComponent.destroy();
        chartComponent = null;
      }
      return originalClose(panel);
    };
  },
};

// Main Application Logic
document.addEventListener("DOMContentLoaded", () => {
  // Initialize Components
  const detailPanel = new DetailPanel({
    wrapperId: "master-detail-wrapper",
    masterId: "masterPanel",
  });

  const chartModal = new CustomModal({
    modalId: "chartModal",
    contentId: "chartModalContent",
    width: "90vw",
  });

  const sensorModal = new CustomModal({
    modalId: "customModal",
    contentId: "customModalContent",
  });
  const confirmModal = new ConfirmModal();

  const table = new CustomTable({
    ...tableConfig,
    containerId: "sensorTableContainer",
    pageSize: 10,
    onEdit: async (row) => {
      if (detailPanel.panels.length > 0) detailPanel.closeLast();

      const s = row.sensor;
      const lp = row.landPlot;
      const d = row.domain;
      const u = row.user;

      const html = `
        <form id="editSensorForm">
          <div class="row g-3">
            <input type="hidden" name="landPlotId" value="${lp?.landPlotId || ""}">
            <input type="hidden" name="domainId" value="${d?.domainId || ""}">
            <input type="hidden" name="userId" value="${u?.userId || ""}">
            <div class="col-md-4">
              <label class="form-label">Mã cảm biến</label>
              <input type="text" name="sensorCode" class="form-control" value="${s?.sensorCode || ""}" readonly>
            </div>
            <div class="col-md-4">
              <label class="form-label">Ngày lắp đặt</label>
              <input type="date" name="installDate" class="form-control" value="${s?.installDate || ""}" readonly>
            </div>
            <div class="col-md-4">
              <label class="form-label">Trạng thái</label>
              <select name="status" class="form-select">
                <option value="ACTIVE" ${
                  s?.status ? "selected" : ""
                }>Hoạt động</option>
                <option value="INACTIVE" ${
                  !s?.status ? "selected" : ""
                }>Ngừng hoạt động</option>
              </select>
            </div>
            <div class="col-md-4">
              <label class="form-label">Mã lô đất</label>
              <input type="text" name="codeIotLandplot" class="form-control" value="${
                lp?.codeIotLandplot || ""
              }" readonly>
            </div>
            <div class="col-md-4">
              <label class="form-label">Mã Vùng trồng</label>
              <input type="text" name="codeIotDomain" class="form-control" value="${
                d?.codeIotDomain || ""
              }" readonly>
            </div>
            <div class="col-md-4">
              <label class="form-label">Mã người dùng</label>
              <input type="text" name="codeIotUser" class="form-control" value="${
                u?.codeIotUser || ""
              }"readonly>
            </div>
            <div class="col-12 threshold-section">
              <h6 class="mb-3">Ngưỡng thông báo</h6>
              <div class="row g-3">
                ${Utils.thresholdFormFields(s)}
              </div>
            </div>
          </div>
          <div class="d-flex justify-content-end mt-3 mb-2">
            <button type="submit" class="btn btn-primary me-2">Lưu</button>
            <button type="button" class="btn btn-secondary" id="cancelBtn">Hủy</button>
          </div>
        </form>
        <h5 class="mt-4">Thông tin Vùng trồng</h5>
        <div class="table-wrapper">
          <table class="custom-table">
            <thead>
              <tr><th>ID</th><th>Tên</th><th>Mô tả</th><th>Mã Vùng trồng</th><th>Hành động</th></tr>
            </thead>
            <tbody>
              ${
                d
                  ? `<tr>
                    <td>${d.domainId}</td>
                    <td>${d.name || ""}</td>
                    <td>${d.description || ""}</td>
                    <td>${d.codeIotDomain || ""}</td>
                    <td class="td-action">
                      <button type="button" class="btn btn-sm btn-outline-info btnShowDomainDetail" title="Xem chi tiết">
                        <i class="bi bi-info-circle"></i>
                      </button>
                    </td>
                  </tr>`
                  : `<tr><td colspan="5" class="text-center" style="font-style: italic; color: #a68a72;">Chưa có thông tin Vùng trồng</td></tr>`
              }
            </tbody>
          </table>
        </div>`;

      const panel = detailPanel.setContent({
        header: "Cập nhật cảm biến",
        body: html,
      });

      panel.querySelector("#editSensorForm").onsubmit = async (e) => {
        e.preventDefault();
        const formData = Object.fromEntries(new FormData(e.target).entries());
        const thresholdPayload = Utils.extractThresholdPayload(formData);

        formData.status = formData.status === "ACTIVE";

        try {
          await App.api.put(App.API.SENSORS.BY_ID(s.sensorId), formData);
          await App.api.put(App.API.SENSORS.THRESHOLDS(s.sensorId), thresholdPayload);
          Toast.success("Cập nhật thành công!");
          detailPanel.close(panel);
          table.loadData();
        } catch (err) {
          console.error(err?.response?.data?.message);
          Toast.error("Có lỗi khi cập nhật cảm biến!");
        }
      };

      panel.querySelector("#cancelBtn").onclick = () =>
        detailPanel.close(panel);

      const btnShowDomainDetail = panel.querySelector(".btnShowDomainDetail");
      if (btnShowDomainDetail) {
        btnShowDomainDetail.onclick = async () => {
          try {
            const res = await App.api.get(
              App.API.SENSORS.WITH_DOMAIN_AND_LANDPLOT(s.sensorId),
            );
            const dataRef = res?.data?.data || {};
            const d = dataRef.domain || null;
            const lp = dataRef.landPlot || null;

            if (detailPanel.panels.length > 0) {
              const lastPanel =
                detailPanel.panels[detailPanel.panels.length - 1];
              if (lastPanel.dataset.type === "domainAndLandPlotDetail") {
                detailPanel.close(lastPanel);
              }
            }

            const domainSection = d
              ? `
                <h6 class="mb-2">Thông tin Vùng trồng</h6>
                <form class="row g-3 mb-3">
                  <div class="col-md-4">
                    <label class="form-label">ID Vùng trồng</label>
                    <input class="form-control" value="${d.domainId}" readonly>
                  </div>
                  <div class="col-md-4">
                    <label class="form-label">Tên</label>
                    <input class="form-control" value="${
                      d.name || ""
                    }" readonly>
                  </div>
                  <div class="col-md-4">
                    <label class="form-label">Code IoT</label>
                    <input class="form-control" value="${
                      d.codeIotDomain || ""
                    }" readonly>
                  </div>
                  <div class="col-12">
                    <label class="form-label">Mô tả</label>
                    <textarea class="form-control" rows="2" readonly>${
                      d.description || ""
                    }</textarea>
                  </div>
                  <div class="col-md-3">
                    <label class="form-label">User ID</label>
                    <input class="form-control" value="${
                      d.userId ?? ""
                    }" readonly>
                  </div>
                  <div class="col-md-3">
                    <label class="form-label">Created By</label>
                    <input class="form-control" value="${
                      d.createdBy ?? ""
                    }" readonly>
                  </div>
                  <div class="col-md-3">
                    <label class="form-label">Created At</label>
                    <input class="form-control" value="${
                      d.createdAt || ""
                    }" readonly>
                  </div>
                  <div class="col-md-3">
                    <label class="form-label">Updated By</label>
                    <input class="form-control" value="${
                      d.updatedBy ?? ""
                    }" readonly>
                  </div>
                  <div class="col-md-3">
                    <label class="form-label">Updated At</label>
                    <input class="form-control" value="${
                      d.updatedAt || ""
                    }" readonly>
                  </div>
                </form>`
              : `<div class="text-center mb-3" style="font-style: italic; color: #a68a72;">Chưa có thông tin Vùng trồng</div>`;

            const landPlotSection = lp
              ? `
                <h6 class="mb-2">Thông tin lô đất</h6>
                <table class="custom-table">
                  <thead><tr><th>ID</th><th>Tên</th><th>Diện tích</th><th>Loại đất</th><th>Domain ID</th><th>User ID</th></tr></thead>
                  <tbody><tr>
                    <td>${lp.landPlotId}</td>
                    <td>${lp.name || ""}</td>
                    <td>${lp.area || ""}</td>
                    <td>${lp.soilType || ""}</td>
                    <td>${lp.domainId || ""}</td>
                    <td>${lp.userId || ""}</td>
                  </tr></tbody>
                </table>`
              : `<div class="text-center" style="font-style: italic; color: #a68a72;">Sensor chưa được gán vào lô đất</div>`;

            const nested = detailPanel.open({
              header: "Chi tiết Vùng trồng & lô đất",
              body: domainSection + landPlotSection,
            });
            nested.dataset.type = "domainAndLandPlotDetail";
          } catch (err) {
            console.error("Error loading domain and landplot detail:", err);
          }
        };
      }
    },

    onDelete: async (row) => {
      try {
        await App.api.delete(App.API.SENSORS.BY_ID(row.sensor.sensorId));
        Toast.success("Xóa cảm biến thành công!");
        table.loadData();
      } catch (error) {
        Toast.error("Không thể xóa cảm biến!");
        console.error(error);
      }
    },
  });

  // Create Sensor Modal
  document.getElementById("btnCreateSensor").addEventListener("click", () => {
    const formHtml = `
      <form id="createSensorForm">
        <div class="mb-3">
          <label for="codeLandPlot" class="form-label">Mã IOT Lô Đất</label>
          <input type="text" class="form-control" id="codeLandPlot" name="codeLandPlot" required>
        </div>
        <div class="mb-3">
          <label for="installDate" class="form-label">Ngày lắp đặt</label>
          <input type="date" class="form-control" id="installDate" name="installDate">
        </div>
      
        <div class="mb-3">
          <label for="status" class="form-label">Trạng thái</label>
          <select name="status" class="form-select" id="status">
            <option value="ACTIVE">Hoạt động</option>
            <option value="INACTIVE">Ngừng hoạt động</option>
          </select>
        </div>
        <div class="threshold-section mb-3">
          <h6 class="mb-3">Ngưỡng thông báo</h6>
          <div class="row g-3">
            ${Utils.thresholdFormFields()}
          </div>
        </div>
        <div class="d-flex justify-content-end">
          <button type="button" class="btn btn-secondary me-2" data-bs-dismiss="modal">Hủy</button>
          <button type="submit" class="btn btn-primary">Lưu</button>
        </div>
      </form>`;

    sensorModal.open({ title: "Thêm cảm biến", body: formHtml });

    const form = document.getElementById("createSensorForm");
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      const formData = new FormData(form);
      const data = Object.fromEntries(formData.entries());
      data.codeLandPlot = data.codeLandPlot;
      data.status = data.status === "ACTIVE";
      Object.assign(data, Utils.extractThresholdPayload(data));

      try {
        const resp = await App.api.post(App.API.SENSORS.ROOT(), data);
        if (resp) {
          Toast.success("Tạo cảm biến thành công!");
          sensorModal.close();
          sensorModal.clearContent();
          table.loadData();
        }
      } catch (error) {
        Toast.error(
          error?.response?.data?.message || "Không thể tạo cảm biến!",
        );
        console.error(error);
      }
    });
  });

  // Search Configuration
  const search = new SearchInput({
    containerId: "search-container",
    onChange: (values) => {
      currentFilters = {};
      if (values.sensorCodeSearch?.trim())
        currentFilters.sensorCode = values.sensorCodeSearch.trim();
      if (values.landPlotIdSearch?.trim())
        currentFilters.codeIotLandplot = values.landPlotIdSearch.trim();
      if (values.domainIdSearch?.trim())
        currentFilters.codeIotDomain = values.domainIdSearch.trim();
      if (values.statusFilter !== undefined && values.statusFilter !== "")
        currentFilters.status = values.statusFilter;
      if (values.userPhone?.trim())
        currentFilters.userPhone = values.userPhone.trim();
      if (values.sortFilter) currentFilters.sortOrder = values.sortFilter;

      console.log("Current filters:", currentFilters);
      table.loadData(1);
    },
    onEnter: () => table.loadData(1),
  });

  search.addTextInput({ id: "sensorCodeSearch", placeholder: "Mã cảm biến" });
  search.addTextInput({ id: "landPlotIdSearch", placeholder: "Mã lô đất" });
  search.addTextInput({ id: "domainIdSearch", placeholder: "Mã Vùng trồng" });
  search.addTextInput({ id: "userPhone", placeholder: "SĐT người dùng" });
  search.addSelect({
    id: "statusFilter",
    label: "Trạng thái",
    options: [
      { value: "", label: "Tất cả" },
      { value: "true", label: "Hoạt động" },
      { value: "false", label: "Ngừng hoạt động" },
    ],
  });
  search.addSelect({
    id: "sortFilter",
    label: "Sắp xếp",
    options: [
      { value: "newest", label: "Mới nhất" },
      { value: "oldest", label: "Cũ nhất" },
    ],
  });
  search.addResetButton({ className: "ms-2" });

  // Event Delegation for Detail Button
  document.addEventListener("click", (e) => {
    if (e.target.closest(".btn-view-detail")) {
      e.preventDefault();
      const btn = e.target.closest(".btn-view-detail");
      try {
        const row = JSON.parse(
          decodeURIComponent(btn.getAttribute("data-row")),
        );
        SensorDetail.openSensorDetail(detailPanel, row.sensor);
      } catch (err) {
        console.error("Lỗi phân tích dữ liệu hàng để xem chi tiết", err);
      }
    }
  });

  document.addEventListener("click", (e) => {
    if (e.target.closest(".btn-delete-sensor")) {
      e.preventDefault();
      const btn = e.target.closest(".btn-delete-sensor");
      try {
        const row = JSON.parse(
          decodeURIComponent(btn.getAttribute("data-row")),
        );
        const sensorId = row?.sensor?.sensorId;
        const sensorCode = row?.sensor?.sensorCode || `#${sensorId}`;

        if (!sensorId) {
          Toast.error("Không tìm thấy cảm biến để xóa!");
          return;
        }

        confirmModal.show(`Bạn có chắc chắn muốn xóa cảm biến ${sensorCode}?`, async () => {
          try {
            await App.api.delete(App.API.SENSORS.BY_ID(sensorId));
            Toast.success("Xóa cảm biến thành công!");
            table.loadData();
          } catch (error) {
            Toast.error(error?.response?.data?.message || "Không thể xóa cảm biến!");
            console.error(error);
          }
        });
      } catch (err) {
        console.error("Lỗi phân tích dữ liệu sensor để xóa", err);
        Toast.error("Không thể đọc dữ liệu cảm biến để xóa!");
      }
    }
  });

  // Load lần đầu
  document.addEventListener("click", (e) => {
    if (e.target.closest(".btn-edit-threshold")) {
      e.preventDefault();
      const btn = e.target.closest(".btn-edit-threshold");
      try {
        const sensor = JSON.parse(
          decodeURIComponent(btn.getAttribute("data-sensor")),
        );
        SensorDetail.openThresholdModal(sensorModal, table, sensor);
      } catch (err) {
        console.error("Lỗi phân tích dữ liệu sensor để cập nhật ngưỡng", err);
      }
    }
  });

  table.loadData().then(() => {
    const selectedId = localStorage.getItem("selectedId");
    const domainId = localStorage.getItem("domainId");
    if (selectedId) {
      const el = document.getElementById("sensorCodeSearch");
      if (el) {
        el.value = selectedId;
        currentFilters.sensorCode = selectedId;
        search.onChange(search.getValues());
        // TODO: USE FOR DEBUG
        //        console.log("selectedId", selectedId);
        //        console.log("search.getValues()", search.getValues());
        //        console.log("currentFilters", currentFilters);
      }
    }
    if (domainId) {
      const el1 = document.getElementById("domainIdSearch");
      if (el1) {
        el1.value = domainId;
        currentFilters.codeIotDomain = domainId;
        search.onChange(search.getValues());
      }
    }
    localStorage.removeItem("selectedId");
    localStorage.removeItem("domainId");
  });
});
