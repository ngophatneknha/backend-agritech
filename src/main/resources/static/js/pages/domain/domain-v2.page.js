/**
 * QUẢN LÝ DOMAINS V2
 * Flow mới:
 * 1. Tạo domain qua Modal (chỉ cần name, description, userId)
 * 2. Sau khi tạo xong -> Mở Detail Panel để cập nhật thông tin
 * 3. Detail Panel cho phép sửa cả domain info và plot info
 * 4. Thêm chức năng collapse cho các card
 */

import { CustomTable } from "/js/components/table.js";
import { DetailPanel } from "/js/components/detail.panel.js";
import { Toast } from "/js/components/toast.js";
import { SearchInput } from "/js/components/search.input.js";
import { CustomModal } from "/js/components/modal.js";
import { AppV2 } from "/js/config/app.config.v2.js";
import { App } from "/js/config/app.config.js";
import { SensorChartComponent } from "/js/components/sensor-chart.component.js";

let currentFilters = {};
let debounceTimer = null;
let customModal = null;
let chartModal = null;

const SENSOR_METRICS = [
  {
    label: "Độ ẩm đất",
    valueKey: "soilMoisture",
    thresholdMinKey: "thresholdSoilMoistureMin",
    thresholdMaxKey: "thresholdSoilMoistureMax",
    unit: "%",
    step: "0.01",
    icon: "bi-droplet-half",
  },
  {
    label: "Nhiệt độ đất",
    valueKey: "soilTemperature",
    thresholdMinKey: "thresholdSoilTemperatureMin",
    thresholdMaxKey: "thresholdSoilTemperatureMax",
    unit: "°C",
    step: "0.01",
    icon: "bi-thermometer-half",
  },
  {
    label: "pH",
    valueKey: "soilPh",
    thresholdMinKey: "thresholdSoilPhMin",
    thresholdMaxKey: "thresholdSoilPhMax",
    unit: "",
    step: "0.01",
    icon: "bi-water",
  },
  {
    label: "EC",
    valueKey: "soilEc",
    thresholdMinKey: "thresholdSoilEcMin",
    thresholdMaxKey: "thresholdSoilEcMax",
    unit: "dS/m",
    step: "0.01",
    icon: "bi-lightning-charge",
  },
  {
    label: "Nitơ (N)",
    valueKey: "nito",
    thresholdMinKey: "thresholdNitoMin",
    thresholdMaxKey: "thresholdNitoMax",
    unit: "mg/kg",
    step: "0.001",
    icon: "bi-flower1",
  },
  {
    label: "Phốt pho (P)",
    valueKey: "photpho",
    thresholdMinKey: "thresholdPhotphoMin",
    thresholdMaxKey: "thresholdPhotphoMax",
    unit: "mg/kg",
    step: "0.001",
    icon: "bi-flower2",
  },
  {
    label: "Kali (K)",
    valueKey: "kali",
    thresholdMinKey: "thresholdKaliMin",
    thresholdMaxKey: "thresholdKaliMax",
    unit: "mg/kg",
    step: "0.001",
    icon: "bi-flower3",
  },
  {
    label: "Mức pin",
    valueKey: "batteryLevel",
    thresholdMinKey: "thresholdBatteryLevelMin",
    thresholdMaxKey: "thresholdBatteryLevelMax",
    unit: "%",
    step: "1",
    icon: "bi-battery-charging",
  },
  {
    label: "Nhiệt độ KK",
    valueKey: "airTemperature",
    thresholdMinKey: "thresholdAirTemperatureMin",
    thresholdMaxKey: "thresholdAirTemperatureMax",
    unit: "°C",
    step: "0.01",
    icon: "bi-thermometer-sun",
  },
  {
    label: "Độ ẩm KK",
    valueKey: "airHumidity",
    thresholdMinKey: "thresholdAirHumidityMin",
    thresholdMaxKey: "thresholdAirHumidityMax",
    unit: "%",
    step: "0.01",
    icon: "bi-moisture",
  },
];

// Utility Functions
const Utils = {
  d: (key) => (_, row) => row.domain?.[key] || "-",
  u: (key) => (_, row) => row.user?.[key] || "-",
  statusBadge: (status) => {
    return status
      ? `<span style="color:#087443;background:#d8f5e0" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Hoạt động</span>`
      : `<span style="color:#8a0033;background:#fde2e7" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Ngừng hoạt động</span>`;
  },

  metric(label, value) {
    return `
      <div class="col">
        <div class="p-3 rounded-3 border" style="background:#f9f5f1">
          <div class="text-uppercase small mb-1" style="color:#7a6a58">${label}</div>
          <div class="fw-semibold">${value}</div>
        </div>
      </div>`;
  },

  safeNum(v) {
    return v == null || v === "" ? "-" : v;
  },

  isNumber(v) {
    return (
      v !== null && v !== undefined && v !== "" && !Number.isNaN(Number(v))
    );
  },

  formatNumber(v) {
    if (!this.isNumber(v)) return "-";
    return Number(v).toLocaleString("vi-VN", { maximumFractionDigits: 3 });
  },

  thresholdMessage(value, thresholdMin, thresholdMax, unit = "") {
    if (
      !this.isNumber(value) ||
      (!this.isNumber(thresholdMin) && !this.isNumber(thresholdMax))
    )
      return "";
    const current = Number(value);
    const min = this.isNumber(thresholdMin) ? Number(thresholdMin) : null;
    const max = this.isNumber(thresholdMax) ? Number(thresholdMax) : null;

    if (max !== null && current > max) {
      const text = `${this.formatNumber(current)}/${this.formatNumber(max)}${unit}`;
      return `<div class="threshold-message threshold-over">vượt ngưỡng: ${text}</div>`;
    }
    if (min !== null && current < min) {
      const text = `${this.formatNumber(current)}/${this.formatNumber(min)}${unit}`;
      return `<div class="threshold-message threshold-under">dưới ngưỡng: ${text}</div>`;
    }

    const stableLimit = max ?? min;
    const text = `${this.formatNumber(current)}/${this.formatNumber(stableLimit)}${unit}`;
    return `<div class="threshold-message threshold-stable">ổn định: ${text}</div>`;
  },

  withThresholdFallback(history, sensor = {}) {
    const item = { ...history };
    SENSOR_METRICS.forEach((metric) => {
      [metric.thresholdMinKey, metric.thresholdMaxKey].forEach((key) => {
        if (!this.isNumber(item?.[key]) && this.isNumber(sensor?.[key])) {
          item[key] = sensor[key];
        }
      });
    });
    return item;
  },

  thresholdImpactChips(history) {
    const chips = SENSOR_METRICS.map((metric) => {
      const value = history?.[metric.valueKey];
      const thresholdMin = history?.[metric.thresholdMinKey];
      const thresholdMax = history?.[metric.thresholdMaxKey];
      if (
        !this.isNumber(value) ||
        (!this.isNumber(thresholdMin) && !this.isNumber(thresholdMax))
      )
        return "";

      const current = Number(value);
      const min = this.isNumber(thresholdMin) ? Number(thresholdMin) : null;
      const max = this.isNumber(thresholdMax) ? Number(thresholdMax) : null;
      let statusClass = "threshold-stable";
      let statusText = "ổn định";
      let compareValue = max ?? min;

      if (max !== null && current > max) {
        statusClass = "threshold-over";
        statusText = "vượt";
        compareValue = max;
      } else if (min !== null && current < min) {
        statusClass = "threshold-under";
        statusText = "dưới";
        compareValue = min;
      }

      return `
        <span class="threshold-chip ${statusClass}">
          ${metric.label}: ${statusText} ${this.formatNumber(current)}/${this.formatNumber(compareValue)}${metric.unit}
        </span>`;
    }).filter(Boolean);

    if (!chips.length) return "";
    return `<div></div>`;
  },

  historyMetricItem(history, metric) {
    const value = history?.[metric.valueKey];
    return `
      <div class="metric-item">
        <div class="metric-label">
          <i class="bi ${metric.icon}"></i> ${metric.label}
        </div>
        <div class="metric-value">${this.safeNum(value)}${metric.unit}</div>
        ${this.thresholdMessage(value, history?.[metric.thresholdMinKey], history?.[metric.thresholdMaxKey], metric.unit)}
      </div>`;
  },

  thresholdFormFields(sensor = {}) {
    return SENSOR_METRICS.map(
      (metric) => `
        <div class="col-md-6">
          <label class="form-label">${metric.label} min${metric.unit ? ` (${metric.unit})` : ""}</label>
          <input
            type="number"
            step="${metric.step}"
            name="${metric.thresholdMinKey}"
            class="form-control"
            value="${sensor?.[metric.thresholdMinKey] ?? ""}"
            placeholder="Nhập ngưỡng dưới"
          />
        </div>
        <div class="col-md-6">
          <label class="form-label">${metric.label} max${metric.unit ? ` (${metric.unit})` : ""}</label>
          <input
            type="number"
            step="${metric.step}"
            name="${metric.thresholdMaxKey}"
            class="form-control"
            value="${sensor?.[metric.thresholdMaxKey] ?? ""}"
            placeholder="Nhập ngưỡng trên"
          />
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

  getQualityText(quality) {
    const qualityMap = { GOOD: "Tốt", WARNING: "Cảnh báo", BAD: "Kém" };
    return qualityMap[quality] || quality || "-";
  },

  modeBadge: (pumpMode) => {
    return pumpMode
      ? `<span style="color:#0056b3;background:#cfe2ff" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Tự động</span>`
      : `<span style="color:#856404;background:#fff3cd" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Thủ công</span>`;
  },

  formatDateTime: (dateTime) => {
    if (!dateTime) return "-";
    return new Date(dateTime).toLocaleString("vi-VN");
  },

  /**
   * Initialize Tempus Dominus DateTime Picker
   */
  initDateTimePicker: (elementId, initialValue = null) => {
    const element = document.getElementById(elementId);
    if (!element) return null;

    // Create input group wrapper
    const inputGroup = document.createElement("div");
    inputGroup.className = "input-group";
    inputGroup.setAttribute("id", `${elementId}_group`);

    // Clone and setup input
    const input = element.cloneNode(true);
    input.setAttribute("data-td-target", `#${elementId}_group`);

    // Create icon button
    const iconButton = document.createElement("button");
    iconButton.className = "btn btn-outline-secondary";
    iconButton.type = "button";
    iconButton.setAttribute("data-td-target", `#${elementId}_group`);
    iconButton.setAttribute("data-td-toggle", "datetimepicker");
    iconButton.innerHTML = '<i class="bi bi-calendar-event"></i>';

    // Replace original element with input group
    element.parentNode.replaceChild(inputGroup, element);
    inputGroup.appendChild(input);
    inputGroup.appendChild(iconButton);

    // Initialize Tempus Dominus
    const picker = new tempusDominus.TempusDominus(inputGroup, {
      display: {
        components: {
          decades: true,
          year: true,
          month: true,
          date: true,
          hours: true,
          minutes: true,
          seconds: true,
        },
        icons: {
          time: "bi bi-clock",
          date: "bi bi-calendar",
          up: "bi bi-arrow-up",
          down: "bi bi-arrow-down",
          previous: "bi bi-chevron-left",
          next: "bi bi-chevron-right",
          today: "bi bi-calendar-check",
          clear: "bi bi-trash",
          close: "bi bi-x",
        },
        theme: "light",
      },
      localization: {
        locale: "vi",
        format: "yyyy-MM-dd HH:mm:ss",
        dayViewHeaderFormat: { month: "long", year: "numeric" },
      },
      stepping: 1,
    });

    // Set initial value if provided
    if (initialValue) {
      try {
        const date = new Date(initialValue);
        if (!isNaN(date.getTime())) {
          // Format date to yyyy-MM-dd HH:mm:ss
          const year = date.getFullYear();
          const month = String(date.getMonth() + 1).padStart(2, "0");
          const day = String(date.getDate()).padStart(2, "0");
          const hours = String(date.getHours()).padStart(2, "0");
          const minutes = String(date.getMinutes()).padStart(2, "0");
          const seconds = String(date.getSeconds()).padStart(2, "0");
          const formattedDate = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;

          // Set value directly to input
          input.value = formattedDate;
        }
      } catch (e) {
        console.error("Error setting initial date:", e);
      }
    }

    return picker;
  },

  /**
   * Get value from Tempus Dominus picker
   */
  getPickerValue: (elementId) => {
    const inputGroup = document.getElementById(`${elementId}_group`);
    if (!inputGroup) return null;

    const input = inputGroup.querySelector("input");
    if (!input || !input.value) return null;

    return input.value;
  },
};

// Table Configuration
const tableConfig = {
  columns: [
    {
      key: "codeIotDomain",
      label: "Mã Vùng trồng",
      render: Utils.d("codeIotDomain"),
    },
    { key: "name", label: "Tên Vùng trồng", render: Utils.d("name") },
    { key: "description", label: "Mô tả", render: Utils.d("description") },
    {
      key: "phoneNumber",
      label: "Số điện thoại",
      render: Utils.u("phoneNumber"),
    },
    {
      key: "plotName",
      label: "Tên mảnh đất",
      render: Utils.d("plotName"),
    },
    {
      key: "plotArea",
      label: "Diện tích (m²)",
      render: (_, row) =>
        row.domain?.plotArea ? row.domain.plotArea.toLocaleString() : "-",
    },
    {
      key: "plotLocation",
      label: "Tọa độ",
      render: (_, row) => {
        const lat = row.domain?.plotLatitude;
        const lng = row.domain?.plotLongitude;
        return lat && lng ? `${lat}, ${lng}` : "-";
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
      const res = await AppV2.api.get(AppV2.API.DOMAINS.LIST(params));

      return res.data?.success && res.data.data
        ? {
            content: res.data.data.content,
            totalElements: res.data.data.totalElements,
          }
        : { content: [], totalElements: 0 };
    } catch (error) {
      console.error("Error fetching domains:", error);
      Toast.error("Không thể tải dữ liệu Vùng trồng");
      return { content: [], totalElements: 0 };
    }
  },
};

// Modal Manager
const ModalManager = {
  /**
   * Tìm kiếm user theo số điện thoại (helper method)
   */
  async searchUserByPhone(phoneInput, userNameLabel, userIdInput) {
    const phone = phoneInput.value.trim();
    if (!phone || phone.length < 9) {
      userNameLabel.textContent = "";
      userIdInput.value = "";
      return;
    }

    try {
      const res = await AppV2.api.get(AppV2.API.DOMAINS.SEARCH_USER(phone));
      if (res.data?.success && res.data.data) {
        const user = res.data.data;
        userNameLabel.textContent = `✓ Tìm thấy: ${user.hoVaTen} (${user.username})`;
        userNameLabel.style.color = "#087443";
        userIdInput.value = user.userId;
      } else {
        userNameLabel.textContent = "✗ Không tìm thấy người dùng";
        userNameLabel.style.color = "#dc3545";
        userIdInput.value = "";
      }
    } catch (error) {
      console.error("Error searching user:", error);
      userNameLabel.textContent = "✗ Lỗi khi tìm kiếm";
      userNameLabel.style.color = "#dc3545";
      userIdInput.value = "";
    }
  },

  /**
   * Tạo và hiển thị modal tạo domain (sử dụng CustomModal có sẵn)
   */
  showCreateModal(onSuccess) {
    const modalHtml = `
      <form id="createDomainForm">
        <div class="mb-3">
          <label class="form-label">Tên Vùng trồng <span class="text-danger">*</span></label>
          <input type="text" name="name" class="form-control" required>
        </div>

        <div class="mb-3">
          <label class="form-label">Mô tả</label>
          <textarea name="description" class="form-control" rows="3"></textarea>
        </div>

        <div class="mb-3">
          <label class="form-label">Số điện thoại người dùng <span class="text-danger">*</span></label>
          <input type="text" id="phoneInput" name="phone" class="form-control" 
                 placeholder="Nhập để tìm kiếm người dùng" required>
          <small class="text-muted">Nhấn Enter hoặc đợi 1 giây để tìm kiếm</small>
        </div>

        <div class="mb-3">
          <label id="userNameLabel" class="form-label text-muted"></label>
          <input type="hidden" id="userIdInput" name="userId" required>
        </div>

        <div class="d-flex justify-content-end gap-2">
          <button type="button" class="btn btn-secondary" id="cancelCreateBtn">Hủy</button>
          <button type="submit" class="btn btn-success" id="submitCreateBtn">Tạo</button>
        </div>
      </form>`;

    customModal.open({
      title: "Tạo mới Vùng trồng",
      body: modalHtml,
    });

    this.attachCreateModalEvents(onSuccess);
  },

  /**
   * Attach events cho modal tạo domain
   */
  attachCreateModalEvents(onSuccess) {
    const form = document.getElementById("createDomainForm");
    const phoneInput = document.getElementById("phoneInput");
    const userNameLabel = document.getElementById("userNameLabel");
    const userIdInput = document.getElementById("userIdInput");
    const submitBtn = document.getElementById("submitCreateBtn");
    const cancelBtn = document.getElementById("cancelCreateBtn");

    // Auto-fill phone và readonly nếu là ROLE_USER
    const loggedUserIotLand = JSON.parse(
      localStorage.getItem("loggedUserIotLand"),
    );
    if (loggedUserIotLand && loggedUserIotLand.roleName === "ROLE_USER") {
      phoneInput.value = loggedUserIotLand.phoneNumber || "";
      phoneInput.readOnly = true;
      phoneInput.style.backgroundColor = "#f0f0f0";

      // Tự động search user để hiển thị thông tin
      if (phoneInput.value.trim()) {
        setTimeout(
          () => this.searchUserByPhone(phoneInput, userNameLabel, userIdInput),
          300,
        );
      }
    }

    // Cancel button
    cancelBtn.onclick = () => customModal.close();

    // Phone search logic
    const searchUser = () =>
      this.searchUserByPhone(phoneInput, userNameLabel, userIdInput);

    // Debounce search (chỉ khi không readonly)
    phoneInput.addEventListener("input", () => {
      if (!phoneInput.readOnly) {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(searchUser, 1000);
      }
    });

    // Enter key to search
    phoneInput.addEventListener("keydown", (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        clearTimeout(debounceTimer);
        searchUser();
      }
    });

    // Submit form
    form.onsubmit = async (e) => {
      e.preventDefault();

      const formData = new FormData(form);
      const data = {
        name: formData.get("name"),
        description: formData.get("description"),
        userId: parseInt(formData.get("userId"), 10),
      };

      if (!data.userId) {
        Toast.error("Vui lòng chọn người dùng");
        return;
      }

      try {
        submitBtn.disabled = true;
        submitBtn.textContent = "Đang tạo...";

        const res = await AppV2.api.post(AppV2.API.DOMAINS.CREATE(), data);

        if (res.data?.success && res.data.data) {
          Toast.success("Tạo domain thành công");
          customModal.close();

          // Callback with created domain
          if (onSuccess) onSuccess(res.data.data);
        } else {
          Toast.error(res.data?.message || "Tạo domain thất bại");
        }
      } catch (error) {
        console.error("Error creating domain:", error);
        Toast.error("Lỗi khi tạo domain");
      } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = "Tạo";
      }
    };
  },
};

// Domain Detail Panel
const DomainDetail = {
  currentActiveTab: "tech", // Default tab
  collapsedStates: {
    serverInfo: false,
    plotInfo: false,
    sensorList: false,
    pumpList: false,
  },

  /**
   * Render pumps table
   */
  renderPumpsTable(pumps) {
    if (!pumps || pumps.length === 0) {
      return `
        <div class="table-wrapper">
          <table class="custom-table">
            <thead>
              <tr>
                <th>Mã máy bơm</th>
                <th>Tên máy bơm</th>
                <th>Chế độ</th>
                <th>Trạng thái</th>
                <th>Hành động</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td colspan="5" class="text-center" style="font-style: italic; color: #a68a72;">
                  Chưa có máy bơm
                </td>
              </tr>
            </tbody>
          </table>
        </div>`;
    }

    return `
      <div class="table-wrapper">
        <table class="custom-table">
          <thead>
            <tr>
              <th>Mã máy bơm</th>
              <th>Tên máy bơm</th>
              <th>Chế độ</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            ${pumps
              .map(
                (p) => `
              <tr>
                <td>${p.codeIotPump || "-"}</td>
                <td>${p.pumpName || "-"}</td>
                <td>${Utils.modeBadge(p.pumpMode)}</td>
                <td>${Utils.statusBadge(p.isActive)}</td>
                <td class="td-action">
                  <button class="btn btn-info-circle btnViewPumpDetail" data-pump-id="${
                    p.idPump
                  }" title="Xem chi tiết">
                    <i class="bi bi-eye"></i>
                  </button>
                  <button class="btn btn-danger-circle btnDeletePump" data-pump-id="${
                    p.idPump
                  }" data-pump-name="${p.pumpName}" title="Xóa">
                    <i class="bi bi-trash"></i>
                  </button>
                </td>
              </tr>`,
              )
              .join("")}
          </tbody>
        </table>
      </div>`;
  },

  /**
   * Render sensors table
   */
  renderSensorsTable(sensors) {
    const header = `
      <div class="table-wrapper">
        <table class="custom-table">
          <thead>
            <tr>
              <th>Mã</th>
              <th>Ngày lắp đặt</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>`;

    if (!sensors || sensors.length === 0) {
      return `${header}
              <tr>
                <td colspan="4" class="text-center" style="font-style: italic; color: #a68a72;">
                  Chưa có cảm biến
                </td>
              </tr>
            </tbody>
          </table>
        </div>`;
    }

    return `${header}
            ${sensors
              .map((s) => {
                const payload = encodeURIComponent(JSON.stringify(s));
                return `
              <tr>
                <td>${s.sensorCode || "-"}</td>
                <td>${
                  s.installDate
                    ? new Date(s.installDate).toLocaleDateString("vi-VN")
                    : "-"
                }</td>
                <td>${Utils.statusBadge(s.status)}</td>
                <td class="td-action">
                  <button class="btn btn-info-circle btnViewSensorHistory" data-sensor-id="${
                    s.sensorId
                  }" data-sensor-code="${s.sensorCode}" title="Xem lịch sử">
                    <i class="bi bi-clock-history"></i>
                  </button>
                  <button class="btn btn-edit-threshold btnEditSensorThreshold" data-sensor="${payload}" title="Cập nhật ngưỡng">
                    <i class="bi bi-sliders"></i>
                  </button>
                  <button class="btn btn-danger-circle btnDeleteSensor" data-sensor="${payload}" title="Xóa cảm biến">
                    <i class="bi bi-trash"></i>
                  </button>
                </td>
              </tr>`;
              })
              .join("")}
          </tbody>
        </table>
      </div>`;
  },

  async openDetailPanel(detailPanel, domainId, table) {
    try {
      // Fetch domain details
      const res = await AppV2.api.get(AppV2.API.DOMAINS.BY_ID(domainId));
      if (!res.data?.success || !res.data.data) {
        Toast.error("Không thể tải Thông tin Vùng trồng");
        return;
      }

      const { domain = {}, user = {} } = res.data.data;

      // Fetch sensors
      let sensors = [];
      try {
        const sensorRes = await AppV2.api.get(
          AppV2.API.DOMAINS.GET_SENSORS(domainId),
        );
        if (sensorRes.data?.success && sensorRes.data.data) {
          sensors = sensorRes.data.data;
        }
      } catch (error) {
        console.error("Error fetching sensors:", error);
      }

      // Fetch pumps by domain
      let pumps = [];
      try {
        const pumpRes = await AppV2.api.get(
          `/pumps/domain/${domain.codeIotDomain}`,
        );
        console.log(
          "Fetching pumps for domain:",
          domain.codeIotDomain,
          "Response:",
          pumpRes,
        );
        if (pumpRes.data?.success && pumpRes.data.data) {
          // API trả về data là array trực tiếp, không phải object có content
          pumps = Array.isArray(pumpRes.data.data) ? pumpRes.data.data : [];
          console.log("Pumps loaded:", pumps.length);
        }
      } catch (error) {
        console.error("Error fetching pumps:", error);
      }

      const html = `
        <form id="editDomainForm">
          <input type="hidden" name="userId" value="${domain.userId || ""}">
          <input type="hidden" name="codeIotDomain" value="${
            domain.codeIotDomain || ""
          }">

          <!-- Card: Thông tin Vùng trồng -->
          <div class="info-card mb-4 collapsible-card">
            <div class="info-card-header" data-collapse-target="serverInfo">
              <div class="d-flex align-items-center">
                <i class="bi bi-database-fill"></i>
                <span class="ms-2">Thông tin Vùng trồng</span>
              </div>
              <i class="bi bi-chevron-${
                this.collapsedStates.serverInfo ? "down" : "up"
              } collapse-icon"></i>
            </div>
            <div class="info-card-body collapse-content ${
              this.collapsedStates.serverInfo ? "collapsed" : ""
            }">
              <div class="row g-3">
                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-upc-scan"></i> Mã Vùng trồng
                    </label>
                    <input type="text" class="form-control-custom" value="${
                      domain.codeIotDomain || ""
                    }" readonly>
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-tag-fill"></i> Tên Vùng trồng <span class="text-danger">*</span>
                    </label>
                    <input type="text" name="name" class="form-control-custom" value="${
                      domain.name || ""
                    }" required placeholder="Nhập tên Vùng trồng">
                  </div>
                </div>

                <div class="col-md-12">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-person-badge"></i> Người dùng
                    </label>
                    <input type="text" class="form-control-custom" value="${
                      user.hoVaTen || "-"
                    } (${user.username || "-"})" readonly>
                  </div>
                </div>

                <div class="col-md-12">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-text-left"></i> Mô tả
                    </label>
                    <textarea name="description" class="form-control-custom" rows="3" 
                              placeholder="Nhập mô tả cho Vùng trồng...">${
                                domain.description || ""
                              }</textarea>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Card: Thông tin mảnh đất -->
          <div class="info-card mb-4 collapsible-card">
            <div class="info-card-header" data-collapse-target="plotInfo">
              <div class="d-flex align-items-center">
                <i class="bi bi-geo-alt-fill"></i>
                <span class="ms-2">Thông tin mảnh đất</span>
              </div>
              <i class="bi bi-chevron-${
                this.collapsedStates.plotInfo ? "down" : "up"
              } collapse-icon"></i>
            </div>
            <div class="info-card-body collapse-content ${
              this.collapsedStates.plotInfo ? "collapsed" : ""
            }">
              <div class="row g-3">
                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-map"></i> Tên mảnh đất
                    </label>
                    <input type="text" name="plotName" class="form-control-custom" 
                           value="${
                             domain.plotName || ""
                           }" placeholder="VD: Vườn A, Khu B...">
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-rulers"></i> Diện tích (m²)
                    </label>
                    <input type="number" name="plotArea" class="form-control-custom" 
                           value="${
                             domain.plotArea || ""
                           }" placeholder="VD: 1000" step="0.01">
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-compass"></i> Vĩ độ (Latitude)
                    </label>
                    <input type="number" name="plotLatitude" class="form-control-custom" 
                           value="${
                             domain.plotLatitude || ""
                           }" placeholder="VD: 10.762622" step="any">
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-compass-fill"></i> Kinh độ (Longitude)
                    </label>
                    <input type="number" name="plotLongitude" class="form-control-custom" 
                           value="${
                             domain.plotLongitude || ""
                           }" placeholder="VD: 106.660172" step="any">
                  </div>
                </div>

                <div class="col-md-12">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-pin-map-fill"></i> Mô tả vị trí
                    </label>
                    <textarea name="plotDescription" class="form-control-custom" rows="3" 
                              placeholder="Mô tả chi tiết về vị trí...">${
                                domain.plotDescription || ""
                              }</textarea>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="d-flex justify-content-end gap-2 mb-4">
            <button type="button" class="btn btn-secondary" id="closePanelBtn">
              <i class="bi bi-x-circle"></i> Đóng
            </button>
            <button type="submit" class="btn btn-success">
              <i class="bi bi-check-circle"></i> Lưu thay đổi
            </button>
          </div>
        </form>

        <!-- Card: Danh sách cảm biến -->
        <div class="info-card collapsible-card mb-4">
          <div class="info-card-header" data-collapse-target="sensorList">
            <div class="d-flex align-items-center">
              <i class="bi bi-robot"></i>
              <span class="ms-2">Danh sách cảm biến (${sensors.length})</span>
            </div>
            <i class="bi bi-chevron-${
              this.collapsedStates.sensorList ? "down" : "up"
            } collapse-icon"></i>
          </div>
          <div class="info-card-body collapse-content ${
            this.collapsedStates.sensorList ? "collapsed" : ""
          }">
            ${this.renderSensorsTable(sensors)}
          </div>
        </div>

        <!-- Card: Danh sách máy bơm -->
        <div class="info-card collapsible-card">
          <div class="info-card-header" data-collapse-target="pumpList">
            <div class="d-flex align-items-center">
              <i class="bi bi-droplet-fill"></i>
              <span class="ms-2">Danh sách máy bơm (${pumps.length})</span>
            </div>
            <i class="bi bi-chevron-${
              this.collapsedStates.pumpList ? "down" : "up"
            } collapse-icon"></i>
          </div>
          <div class="info-card-body collapse-content ${
            this.collapsedStates.pumpList ? "collapsed" : ""
          }">
            <div class="d-flex justify-content-end mb-3">
              <button class="btn btn-success btnAddPump" data-domain-id="${domainId}" data-domain-code="${
                domain.codeIotDomain
              }">
                <i class="bi bi-plus-lg"></i> Thêm máy bơm
              </button>
            </div>
            ${this.renderPumpsTable(pumps)}
          </div>
        </div>`;

      const panel = detailPanel.setContent({
        header: `Chi tiết Vùng trồng: ${domain.name}`,
        body: html,
      });

      this.attachDetailEvents(panel, detailPanel, domain, domainId, table);
    } catch (error) {
      console.error("Error opening detail panel:", error);
      Toast.error("Lỗi khi tải Thông tin Vùng trồng");
    }
  },

  /**
   * Attach events cho detail panel
   */
  attachDetailEvents(panel, detailPanel, domain, domainId, table) {
    // Collapse functionality
    panel.querySelectorAll("[data-collapse-target]").forEach((header) => {
      header.style.cursor = "pointer";
      header.addEventListener("click", () => {
        const target = header.getAttribute("data-collapse-target");
        const content = header.nextElementSibling;
        const icon = header.querySelector(".collapse-icon");

        if (content && icon) {
          const isCollapsed = content.classList.contains("collapsed");

          if (isCollapsed) {
            content.classList.remove("collapsed");
            icon.classList.remove("bi-chevron-down");
            icon.classList.add("bi-chevron-up");
            this.collapsedStates[target] = false;
          } else {
            content.classList.add("collapsed");
            icon.classList.remove("bi-chevron-up");
            icon.classList.add("bi-chevron-down");
            this.collapsedStates[target] = true;
          }
        }
      });
    });

    // Update domain form (full update với cả basic info và plot info)
    panel.querySelector("#editDomainForm").onsubmit = async (e) => {
      e.preventDefault();
      const formData = new FormData(e.target);

      const data = {
        name: formData.get("name"),
        description: formData.get("description"),
        userId: parseInt(formData.get("userId"), 10),
        codeIotDomain: formData.get("codeIotDomain"),
        plotName: formData.get("plotName") || null,
        plotArea: formData.get("plotArea")
          ? parseFloat(formData.get("plotArea"))
          : null,
        plotLatitude: formData.get("plotLatitude")
          ? parseFloat(formData.get("plotLatitude"))
          : null,
        plotLongitude: formData.get("plotLongitude")
          ? parseFloat(formData.get("plotLongitude"))
          : null,
        plotDescription: formData.get("plotDescription") || null,
      };

      try {
        const res = await AppV2.api.put(
          AppV2.API.DOMAINS.UPDATE(domain.domainId),
          data,
        );

        if (res.data?.success) {
          Toast.success("Cập nhật domain thành công");
          table.loadData();

          // Reload panel with updated data
          detailPanel.close(panel);
          this.openDetailPanel(detailPanel, domain.domainId, table);
        } else {
          Toast.error(res.data?.message || "Cập nhật thất bại");
        }
      } catch (error) {
        console.error("Error updating domain:", error);
        Toast.error("Lỗi khi cập nhật domain");
      }
    };

    // Close button
    panel.querySelector("#closePanelBtn").onclick = () => {
      detailPanel.close(panel);
    };

    // View sensor history buttons - Mở modal thay vì panel
    panel.querySelectorAll(".btnViewSensorHistory").forEach((btn) => {
      btn.addEventListener("click", async () => {
        const sensorId = parseInt(btn.dataset.sensorId, 10);
        const sensorCode = btn.dataset.sensorCode;
        await DomainDetail.openSensorHistoryModal(sensorId, sensorCode);
      });
    });

    panel.querySelectorAll(".btnEditSensorThreshold").forEach((btn) => {
      btn.addEventListener("click", async () => {
        try {
          const sensor = JSON.parse(decodeURIComponent(btn.dataset.sensor));
          await DomainDetail.openSensorThresholdModal(sensor, () => {
            detailPanel.close(panel);
            DomainDetail.openDetailPanel(detailPanel, domainId, table);
          });
        } catch (error) {
          console.error("Error parsing sensor threshold payload:", error);
          Toast.error("Không thể mở form cập nhật ngưỡng");
        }
      });
    });

    panel.querySelectorAll(".btnDeleteSensor").forEach((btn) => {
      btn.addEventListener("click", async () => {
        try {
          const sensor = JSON.parse(decodeURIComponent(btn.dataset.sensor));
          await this.deleteSensor(sensor, domainId, detailPanel, table, panel);
        } catch (error) {
          console.error("Error parsing sensor delete payload:", error);
          Toast.error("Không thể đọc dữ liệu cảm biến để xóa");
        }
      });
    });

    // Add pump button
    const btnAddPump = panel.querySelector(".btnAddPump");
    if (btnAddPump) {
      btnAddPump.addEventListener("click", () => {
        const domainCode = btnAddPump.dataset.domainCode;
        this.showCreatePumpModal(domainCode, domainId, detailPanel, table);
      });
    }

    // View pump detail buttons
    panel.querySelectorAll(".btnViewPumpDetail").forEach((btn) => {
      btn.addEventListener("click", async () => {
        const pumpId = parseInt(btn.dataset.pumpId, 10);
        await this.openPumpDetailModal(pumpId, domainId, detailPanel, table);
      });
    });

    // Delete pump buttons
    panel.querySelectorAll(".btnDeletePump").forEach((btn) => {
      btn.addEventListener("click", async () => {
        const pumpId = parseInt(btn.dataset.pumpId, 10);
        const pumpName = btn.dataset.pumpName;
        await this.deletePump(pumpId, pumpName, domainId, detailPanel, table);
      });
    });
  },

  /**
   * Delete sensor với modal xác nhận
   */
  async deleteSensor(sensor, domainId, detailPanel, table, panel) {
    const sensorId = sensor?.sensorId;
    const sensorCode = sensor?.sensorCode || `#${sensorId}`;
    const safeSensorCode = String(sensorCode).replace(
      /[&<>"']/g,
      (ch) =>
        ({
          "&": "&amp;",
          "<": "&lt;",
          ">": "&gt;",
          '"': "&quot;",
          "'": "&#39;",
        })[ch],
    );

    if (!sensorId) {
      Toast.error("Không tìm thấy cảm biến để xóa");
      return;
    }

    const confirmHtml = `
      <div class="text-center py-3">
        <h6 class="mb-3">Bạn có chắc chắn muốn xóa cảm biến "<strong>${safeSensorCode}</strong>"?</h6>
        <p class="text-muted small mb-4">Hành động này sẽ xóa cảm biến và lịch sử liên quan.</p>
        <div class="d-flex justify-content-center gap-2">
          <button type="button" class="btn btn-secondary" id="cancelDeleteSensorBtn">Hủy</button>
          <button type="button" class="btn btn-danger" id="confirmDeleteSensorBtn">Xóa</button>
        </div>
      </div>`;

    customModal.open({
      title: "Xác nhận xóa cảm biến",
      body: confirmHtml,
    });

    document.getElementById("cancelDeleteSensorBtn").onclick = () =>
      customModal.close();

    document.getElementById("confirmDeleteSensorBtn").onclick = async () => {
      const deleteBtn = document.getElementById("confirmDeleteSensorBtn");
      const resetDeleteButton = () => {
        deleteBtn.disabled = false;
        deleteBtn.textContent = "Xóa";
      };

      try {
        deleteBtn.disabled = true;
        deleteBtn.textContent = "Đang xóa...";

        const res = await App.api.delete(App.API.SENSORS.BY_ID(sensorId));
        if (res.data?.success === false) {
          Toast.error(res.data?.message || "Xóa cảm biến thất bại");
          resetDeleteButton();
          return;
        }

        Toast.success("Xóa cảm biến thành công");
        customModal.close();
        if (panel) {
          detailPanel.close(panel);
        } else {
          detailPanel.close();
        }
        table.loadData?.();
        this.openDetailPanel(detailPanel, domainId, table);
      } catch (error) {
        console.error("Error deleting sensor:", error);
        Toast.error(error?.response?.data?.message || "Lỗi khi xóa cảm biến");
        resetDeleteButton();
      }
    };
  },

  /**
   * Mở modal lịch sử sensor với tabs
   */
  async openSensorThresholdModal(sensor, onSuccess) {
    const formHtml = `
      <form id="domainSensorThresholdForm">
        <div class="threshold-form-section">
          <div class="row g-3">
            ${Utils.thresholdFormFields(sensor)}
          </div>
        </div>
        <div class="d-flex justify-content-end mt-3">
          <button type="button" class="btn btn-secondary me-2" id="cancelThresholdBtn">Hủy</button>
          <button type="submit" class="btn btn-primary">Lưu ngưỡng</button>
        </div>
      </form>`;

    customModal.open({
      title: `Cập nhật ngưỡng: ${sensor?.sensorCode || ""}`,
      body: formHtml,
    });

    const form = document.getElementById("domainSensorThresholdForm");
    const cancelBtn = document.getElementById("cancelThresholdBtn");
    cancelBtn.onclick = () => customModal.close();
    form.onsubmit = async (e) => {
      e.preventDefault();
      const data = Object.fromEntries(new FormData(e.target).entries());
      const payload = Utils.extractThresholdPayload(data);

      try {
        await App.api.put(App.API.SENSORS.THRESHOLDS(sensor.sensorId), payload);
        Toast.success("Cập nhật ngưỡng thành công");
        customModal.close();
        onSuccess?.();
      } catch (error) {
        console.error("Error updating sensor thresholds:", error);
        Toast.error(
          error?.response?.data?.message || "Không thể cập nhật ngưỡng",
        );
      }
    };
  },

  async openSensorHistoryModal(sensorId, sensorCode) {
    try {
      // Fetch sensor histories
      const res = await App.api.get(`/sensor-history`, {
        params: {
          sensorId,
          page: 1,
          size: 100,
          sortOrder: "DESC",
        },
      });

      if (!res.data?.success || !res.data.data) {
        Toast.error("Không thể tải lịch sử cảm biến");
        return;
      }

      const histories = res.data.data.content || [];
      let sensorThresholds = {};

      try {
        const sensorRes = await App.api.get(App.API.SENSORS.BY_ID(sensorId));
        sensorThresholds = sensorRes.data?.data || {};
      } catch (error) {
        console.warn(
          "Unable to load current sensor thresholds for history fallback",
          error,
        );
      }

      if (histories.length === 0) {
        Toast.info("Chưa có dữ liệu lịch sử cho cảm biến này");
        return;
      }

      const currentActiveTab = this.currentActiveTab;

      const html = `
        <ul class="nav nav-tabs modal-tabs-custom mb-3" role="tablist">
          <li class="nav-item" role="presentation">
            <button class="nav-link ${
              currentActiveTab === "tech" ? "active" : ""
            }" 
                    id="modal-tech-tab" data-bs-toggle="tab" data-bs-target="#modal-tech-content" 
                    type="button" role="tab">
              <i class="bi bi-cpu"></i> Thông số kỹ thuật
            </button>
          </li>
          <li class="nav-item" role="presentation">
            <button class="nav-link ${
              currentActiveTab === "chart" ? "active" : ""
            }" 
                    id="modal-chart-tab" data-bs-toggle="tab" data-bs-target="#modal-chart-content" 
                    type="button" role="tab">
              <i class="bi bi-graph-up"></i> Biểu đồ
            </button>
          </li>
        </ul>

        <div class="tab-content tab-content-custom">
          <!-- Tab: Thông số kỹ thuật - Card Grid -->
          <div class="tab-pane fade ${
            currentActiveTab === "tech" ? "show active" : ""
          }" 
               id="modal-tech-content" role="tabpanel">
            <div class="history-cards-grid">
              ${histories
                .map((h) => {
                  const displayHistory = Utils.withThresholdFallback(
                    h,
                    sensorThresholds,
                  );
                  const qualityClass =
                    h.quality === "GOOD"
                      ? "quality-good"
                      : h.quality === "WARNING"
                        ? "quality-warning"
                        : "quality-bad";

                  return `
                    <div class="history-card">
                      <div class="history-card-header">
                        <div class="history-card-time">
                          <i class="bi bi-clock"></i> ${
                            h.recordAt
                              ? new Date(h.recordAt).toLocaleString("vi-VN")
                              : "-"
                          }
                        </div>
                        
                      </div>
                      ${Utils.thresholdImpactChips(displayHistory)}
                      <div class="history-card-metrics">
                        ${SENSOR_METRICS.map((metric) => Utils.historyMetricItem(displayHistory, metric)).join("")}
                      </div>
                    </div>`;
                })
                .join("")}
            </div>
          </div>

          <!-- Tab: Biểu đồ -->
          <div class="tab-pane fade ${
            currentActiveTab === "chart" ? "show active" : ""
          }" 
               id="modal-chart-content" role="tabpanel">
            <div id="sensorChartContainerSmall"></div>
          </div>
        </div>`;

      customModal.open({
        title: `Lịch sử cảm biến: ${sensorCode}`,
        body: html,
      });

      // Attach events
      this.attachModalEvents(sensorId, histories);

      // Render chart nếu tab chart đang active
      if (currentActiveTab === "chart") {
        setTimeout(() => this.renderSmallChart(sensorId), 100);
      }
    } catch (error) {
      console.error("Error loading sensor history:", error);
      Toast.error("Lỗi khi tải lịch sử cảm biến");
    }
  },

  /**
   * Attach events cho modal
   */
  attachModalEvents(sensorId, histories) {
    // Tab switching - Save state và render chart khi cần
    document.querySelectorAll('[data-bs-toggle="tab"]').forEach((tab) => {
      tab.addEventListener("shown.bs.tab", (e) => {
        if (e.target.id === "modal-tech-tab") {
          this.currentActiveTab = "tech";
        } else if (e.target.id === "modal-chart-tab") {
          this.currentActiveTab = "chart";
          // Render chart với SensorChartComponent
          setTimeout(() => this.renderSmallChart(sensorId), 100);
        }
      });
    });
  },

  /**
   * Render biểu đồ nhỏ trong modal
   */
  renderSmallChart(sensorId) {
    const container = document.getElementById("sensorChartContainerSmall");
    if (!container) {
      console.error("Chart container not found");
      return;
    }

    // Khởi tạo SensorChartComponent với sensorId và chartModal (global variable)
    // chartModal được khởi tạo trong DOMContentLoaded
    if (typeof chartModal === "undefined" || !chartModal) {
      console.error("chartModal is not initialized");
      return;
    }

    const chartComponent = new SensorChartComponent(
      "sensorChartContainerSmall",
      sensorId,
      chartModal,
    );
    chartComponent.render();
  },

  /**
   * Show modal tạo pump mới
   */
  async showCreatePumpModal(domainCode, domainId, detailPanel, table) {
    const modalHtml = `
      <form id="createPumpForm">
        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">
              <i class="bi bi-droplet-fill text-primary"></i> Tên máy bơm <span class="text-danger">*</span>
            </label>
            <input type="text" name="pumpName" class="form-control" required placeholder="Nhập tên máy bơm...">
          </div>

          <div class="col-md-6 mb-3">
            <label class="form-label">
              <i class="bi bi-server text-success"></i> Domain
            </label>
            <input type="text" class="form-control" value="${domainCode}" disabled>
            <input type="hidden" name="idDomain" value="${domainCode}">
          </div>
        </div>

        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">
              <i class="bi bi-gear-fill text-info"></i> Chế độ
            </label>
            <select name="pumpMode" id="createPumpModeSelect" class="form-control">
              <option value="true">Tự động</option>
              <option value="false">Thủ công</option>
            </select>
          </div>

          <div class="col-md-6 mb-3" id="createStatusField" style="display: none;">
            <label class="form-label">
              <i class="bi bi-toggle-on text-warning"></i> Trạng thái
            </label>
            <select name="isActive" class="form-control">
              <option value="true">Hoạt động</option>
              <option value="false">Ngừng hoạt động</option>
            </select>
          </div>
        </div>

        <div class="row" id="createStartTimeField" style="display: block;">
          <div class="col-md-6 mb-3">
            <label class="form-label">
              <i class="bi bi-clock text-success"></i> Thời gian bắt đầu
            </label>
            <input type="text" id="createStartTime" name="startTime" class="form-control" placeholder="Chọn thời gian...">
          </div>

          <div class="col-md-6 mb-3" id="createEndTimeField">
            <label class="form-label">
              <i class="bi bi-clock-history text-danger"></i> Thời gian kết thúc
            </label>
            <input type="text" id="createEndTime" name="endTime" class="form-control" placeholder="Chọn thời gian...">
          </div>
        </div>

        <div class="d-flex justify-content-end gap-2 mt-3">
          <button type="button" class="btn btn-secondary" id="cancelCreatePumpBtn">Hủy</button>
          <button type="submit" class="btn btn-success" id="submitCreatePumpBtn">Tạo</button>
        </div>
      </form>`;

    customModal.open({
      title: "Tạo mới máy bơm",
      body: modalHtml,
      width: "700px",
    });

    // Attach events
    const form = document.getElementById("createPumpForm");
    const submitBtn = document.getElementById("submitCreatePumpBtn");
    const cancelBtn = document.getElementById("cancelCreatePumpBtn");

    // Initialize DateTime Pickers
    const startTimePicker = Utils.initDateTimePicker("createStartTime");
    const endTimePicker = Utils.initDateTimePicker("createEndTime");

    // Toggle fields based on pump mode
    const pumpModeSelect = document.getElementById("createPumpModeSelect");
    const startTimeField = document.getElementById("createStartTimeField");
    const endTimeField = document.getElementById("createEndTimeField");
    const statusField = document.getElementById("createStatusField");

    pumpModeSelect.addEventListener("change", function () {
      const isAutomatic = this.value === "true";
      startTimeField.style.display = isAutomatic ? "block" : "none";
      endTimeField.style.display = isAutomatic ? "block" : "none";
      statusField.style.display = isAutomatic ? "none" : "block";
    });

    // Cancel button
    cancelBtn.onclick = () => customModal.close();

    // Submit form
    form.onsubmit = async (e) => {
      e.preventDefault();

      const formData = new FormData(form);

      // Helper function to format datetime for backend (ISO 8601: yyyy-MM-dd'T'HH:mm:ss)
      const formatDateTime = (value) => {
        if (!value) return null;
        try {
          // Input format: yyyy-MM-dd HH:mm:ss
          // Output format: yyyy-MM-ddTHH:mm:ss
          return value.replace(" ", "T");
        } catch (e) {
          console.error("Error formatting datetime:", e);
          return null;
        }
      };

      const pumpMode = formData.get("pumpMode") === "true";
      const data = {
        pumpName: formData.get("pumpName"),
        idDomain: formData.get("idDomain"),
        pumpMode: pumpMode,
        startTime: pumpMode
          ? formatDateTime(Utils.getPickerValue("createStartTime"))
          : null,
        endTime: pumpMode
          ? formatDateTime(Utils.getPickerValue("createEndTime"))
          : null,
        isActive: !pumpMode ? formData.get("isActive") === "true" : true,
      };

      try {
        submitBtn.disabled = true;
        submitBtn.textContent = "Đang tạo...";

        const res = await AppV2.api.post("/pumps", data);

        if (res.data?.success) {
          Toast.success("Tạo máy bơm thành công");
          customModal.close();

          // Reload detail panel
          detailPanel.close();
          this.openDetailPanel(detailPanel, domainId, table);
        } else {
          Toast.error(res.data?.message || "Tạo máy bơm thất bại");
        }
      } catch (error) {
        console.error("Error creating pump:", error);
        Toast.error("Lỗi khi tạo máy bơm");
      } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = "Tạo";
      }
    };
  },

  /**
   * Open modal pump detail với khả năng chỉnh sửa
   */
  async openPumpDetailModal(pumpId, domainId, detailPanel, table) {
    try {
      // Fetch pump details
      const res = await AppV2.api.get(`/pumps/${pumpId}`);

      if (res.data.success === false) {
        Toast.error("Không thể tải thông tin máy bơm");
        return;
      }

      const pump = res.data.data;

      // Format datetime for input (YYYY-MM-DD HH:mm:ss)
      const formatForInput = (dateTime) => {
        if (!dateTime) return "";
        try {
          const date = new Date(dateTime);
          const year = date.getFullYear();
          const month = String(date.getMonth() + 1).padStart(2, "0");
          const day = String(date.getDate()).padStart(2, "0");
          const hours = String(date.getHours()).padStart(2, "0");
          const minutes = String(date.getMinutes()).padStart(2, "0");
          const seconds = String(date.getSeconds()).padStart(2, "0");
          return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
        } catch (e) {
          return "";
        }
      };

      const modalHtml = `
        <form id="editPumpForm">
          <div class="row">
            <div class="col-md-6 mb-3">
              <label class="form-label">
                <i class="bi bi-hash text-secondary"></i> Mã máy bơm
              </label>
              <input type="text" class="form-control" value="${
                pump.codeIotPump || ""
              }" disabled>
            </div>

            <div class="col-md-6 mb-3">
              <label class="form-label">
                <i class="bi bi-droplet-fill text-primary"></i> Tên máy bơm <span class="text-danger">*</span>
              </label>
              <input type="text" name="pumpName" class="form-control" value="${
                pump.pumpName || ""
              }" required placeholder="Nhập tên máy bơm...">
            </div>
          </div>

          <div class="row">
            <div class="col-md-6 mb-3">
              <label class="form-label">
                <i class="bi bi-server text-success"></i> Domain
              </label>
              <input type="text" class="form-control" value="${
                pump.idDomain || ""
              }" disabled>
            </div>

            <div class="col-md-6 mb-3">
              <label class="form-label">
                <i class="bi bi-gear-fill text-info"></i> Chế độ
              </label>
              <select name="pumpMode" id="editPumpModeSelect" class="form-control">
                <option value="true" ${
                  pump.pumpMode ? "selected" : ""
                }>Tự động</option>
                <option value="false" ${
                  !pump.pumpMode ? "selected" : ""
                }>Thủ công</option>
              </select>
            </div>
          </div>

          <div class="row" id="editStartTimeField" style="display: ${
            pump.pumpMode ? "block" : "none"
          };">
            <div class="col-md-6 mb-3">
              <label class="form-label">
                <i class="bi bi-clock text-success"></i> Thời gian bắt đầu
              </label>
              <input type="text" id="editStartTime" name="startTime" class="form-control" placeholder="Chọn thời gian...">
            </div>

            <div class="col-md-6 mb-3" id="editEndTimeField">
              <label class="form-label">
                <i class="bi bi-clock-history text-danger"></i> Thời gian kết thúc
              </label>
              <input type="text" id="editEndTime" name="endTime" class="form-control" placeholder="Chọn thời gian...">
            </div>
          </div>

          <div class="row" id="editStatusField" style="display: ${
            pump.pumpMode ? "none" : "block"
          };">
            <div class="col-md-6 mb-3">
              <label class="form-label">
                <i class="bi bi-toggle-on text-warning"></i> Trạng thái
              </label>
              <select name="isActive" class="form-control">
                <option value="true" ${
                  pump.isActive ? "selected" : ""
                }>Hoạt động</option>
                <option value="false" ${
                  !pump.isActive ? "selected" : ""
                }>Ngừng hoạt động</option>
              </select>
            </div>
          </div>

          <div class="d-flex justify-content-end gap-2 mt-3">
            <button type="button" class="btn btn-secondary" id="cancelEditPumpBtn">Đóng</button>
            <button type="submit" class="btn btn-success" id="submitEditPumpBtn">Lưu thay đổi</button>
          </div>
        </form>`;

      customModal.open({
        title: `Chi tiết máy bơm: ${pump.pumpName}`,
        body: modalHtml,
        width: "700px",
      });

      // Attach events
      const form = document.getElementById("editPumpForm");
      const submitBtn = document.getElementById("submitEditPumpBtn");
      const cancelBtn = document.getElementById("cancelEditPumpBtn");

      // Initialize DateTime Pickers with initial values
      const startTimePicker = Utils.initDateTimePicker(
        "editStartTime",
        pump.startTime,
      );
      const endTimePicker = Utils.initDateTimePicker(
        "editEndTime",
        pump.endTime,
      );

      // Toggle fields based on pump mode
      const pumpModeSelect = document.getElementById("editPumpModeSelect");
      const startTimeField = document.getElementById("editStartTimeField");
      const endTimeField = document.getElementById("editEndTimeField");
      const statusField = document.getElementById("editStatusField");

      pumpModeSelect.addEventListener("change", function () {
        const isAutomatic = this.value === "true";
        startTimeField.style.display = isAutomatic ? "block" : "none";
        endTimeField.style.display = isAutomatic ? "block" : "none";
        statusField.style.display = isAutomatic ? "none" : "block";
      });

      // Cancel button
      cancelBtn.onclick = () => customModal.close();

      // Submit form
      form.onsubmit = async (e) => {
        e.preventDefault();

        const formData = new FormData(form);

        // Helper function to format datetime for backend (ISO 8601: yyyy-MM-dd'T'HH:mm:ss)
        const formatDateTime = (value) => {
          if (!value) return null;
          try {
            return value.replace(" ", "T");
          } catch (e) {
            console.error("Error formatting datetime:", e);
            return null;
          }
        };

        const pumpMode = formData.get("pumpMode") === "true";
        const data = {
          pumpName: formData.get("pumpName"),
          idDomain: pump.idDomain,
          pumpMode: pumpMode,
          startTime: pumpMode
            ? formatDateTime(Utils.getPickerValue("editStartTime"))
            : null,
          endTime: pumpMode
            ? formatDateTime(Utils.getPickerValue("editEndTime"))
            : null,
          isActive: !pumpMode ? formData.get("isActive") === "true" : true,
        };

        try {
          submitBtn.disabled = true;
          submitBtn.textContent = "Đang lưu...";

          const res = await AppV2.api.put(`/pumps/${pumpId}`, data);

          if (res.data?.success) {
            Toast.success("Cập nhật máy bơm thành công");
            customModal.close();

            // Reload detail panel
            detailPanel.close();
            this.openDetailPanel(detailPanel, domainId, table);
          } else {
            Toast.error(res.data?.message || "Cập nhật thất bại");
          }
        } catch (error) {
          console.error("Error updating pump:", error);
          Toast.error("Lỗi khi cập nhật máy bơm");
        } finally {
          submitBtn.disabled = false;
          submitBtn.textContent = "Lưu thay đổi";
        }
      };
    } catch (error) {
      console.error("Error opening pump detail:", error);
      Toast.error("Lỗi khi tải thông tin máy bơm");
    }
  },

  /**
   * Delete pump với modal xác nhận
   */
  async deletePump(pumpId, pumpName, domainId, detailPanel, table) {
    const confirmHtml = `
      <div class="text-center py-3">
        <h6 class="mb-3">Bạn có chắc chắn muốn xóa máy bơm "<strong>${pumpName}</strong>"?</h6>
        <p class="text-muted small mb-4">Hành động này không thể hoàn tác!</p>
        <div class="d-flex justify-content-center gap-2">
          <button type="button" class="btn btn-secondary" id="cancelDeleteBtn">Hủy</button>
          <button type="button" class="btn btn-danger" id="confirmDeleteBtn">Xóa</button>
        </div>
      </div>`;

    customModal.open({
      title: "Xác nhận xóa",
      body: confirmHtml,
      width: "500px",
    });

    // Cancel button
    document.getElementById("cancelDeleteBtn").onclick = () =>
      customModal.close();

    // Confirm delete button
    document.getElementById("confirmDeleteBtn").onclick = async () => {
      try {
        const deleteBtn = document.getElementById("confirmDeleteBtn");
        deleteBtn.disabled = true;
        deleteBtn.textContent = "Đang xóa...";

        const res = await AppV2.api.delete(`/pumps/${pumpId}`);

        if (res.data?.success) {
          Toast.success("Xóa máy bơm thành công");
          customModal.close();

          // Reload detail panel
          detailPanel.close();
          this.openDetailPanel(detailPanel, domainId, table);
        } else {
          Toast.error(res.data?.message || "Xóa máy bơm thất bại");
          deleteBtn.disabled = false;
          deleteBtn.textContent = "Xóa";
        }
      } catch (error) {
        console.error("Error deleting pump:", error);
        Toast.error("Lỗi khi xóa máy bơm");
        const deleteBtn = document.getElementById("confirmDeleteBtn");
        deleteBtn.disabled = false;
        deleteBtn.textContent = "Xóa";
      }
    };
  },
};

// Main Application Logic
document.addEventListener("DOMContentLoaded", () => {
  // Initialize Modals
  customModal = new CustomModal({
    modalId: "customModal",
    contentId: "customModalContent",
    width: "70vw",
  });

  chartModal = new CustomModal({
    modalId: "chartModal",
    contentId: "chartModalContent",
    width: "90vw",
  });

  // Initialize Components
  const detailPanel = new DetailPanel({
    wrapperId: "master-detail-wrapper",
    masterId: "masterPanel",
  });

  const table = new CustomTable({
    ...tableConfig,
    containerId: "domainTableContainer",
    pageSize: 10,

    onEdit: async (domainWithUser) => {
      await DomainDetail.openDetailPanel(
        detailPanel,
        domainWithUser.domain.domainId,
        table,
      );
    },

    onDelete: async (domain) => {
      const loggedUser = JSON.parse(localStorage.getItem("loggedUserIotLand"));
      if (loggedUser?.roleName === "ROLE_USER") {
        Toast.warning("Bạn không có quyền xóa domain");
        return;
      }
      try {
        const res = await App.api.delete(
          App.API.DOMAINS.BY_ID(domain.domainId),
        );
        if (!res) {
          Toast.error("Xóa thất bại!");
          return;
        }
        Toast.success("Xóa domain thành công!");
        table.loadData();
      } catch (error) {
        Toast.error("Có lỗi khi xóa domain!");
      }
    },
  });

  // Create Domain Button - Show Modal
  const btnCreate = document.getElementById("btnCreateDomain");
  // Ẩn nút thêm mới domain nếu là ROLE_USER
  const loggedUser = JSON.parse(localStorage.getItem("loggedUserIotLand"));
  if (loggedUser?.roleName === "ROLE_USER") {
    document.getElementById("btnCreateDomain").style.display = "none";
  }

  if (btnCreate) {
    btnCreate.addEventListener("click", () => {
      ModalManager.showCreateModal((createdDomain) => {
        table.loadData();
        DomainDetail.openDetailPanel(
          detailPanel,
          createdDomain.domainId,
          table,
        );
      });
    });
  }

  // Search Configuration
  const search = new SearchInput({
    containerId: "search-container",
    onChange: (values) => {
      currentFilters = {};
      if (values.searchDomain?.trim())
        currentFilters.searchDomain = values.searchDomain.trim();
      if (values.searchUserName?.trim())
        currentFilters.searchUserName = values.searchUserName.trim();
      if (values.searchUserPhone?.trim())
        currentFilters.searchUserPhone = values.searchUserPhone.trim();
      if (values.searchUserEmail?.trim())
        currentFilters.searchUserEmail = values.searchUserEmail.trim();
      table.loadData(1);
    },
    onEnter: () => table.loadData(1),
  });

  search.addTextInput({
    id: "searchDomain",
    placeholder: "Mã hoặc tên Vùng trồng",
  });
  search.addTextInput({
    id: "searchUserName",
    placeholder: "Mã hoặc tên người dùng",
  });
  search.addTextInput({ id: "searchUserPhone", placeholder: "Số điện thoại" });
  search.addTextInput({ id: "searchUserEmail", placeholder: "Email" });
  search.addResetButton({ className: "ms-2" });

  // Initial Load
  table.loadData();

  // Add custom CSS for collapse animation
  const style = document.createElement("style");
  style.textContent = `
    .collapsible-card .info-card-header {
      cursor: pointer;
      user-select: none;
      transition: background-color 0.2s;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .collapsible-card .info-card-header:hover {
      background-color: #ffffff;
    }

    .collapse-content {
      max-height: 2000px;
      overflow: hidden;
      transition: max-height 0.3s ease-out, opacity 0.3s ease-out, padding 0.3s ease-out;
      opacity: 1;
    }

    .collapse-content.collapsed {
      max-height: 0;
      opacity: 0;
      padding-top: 0 !important;
      padding-bottom: 0 !important;
    }

    .collapse-icon {
      transition: transform 0.3s ease;
      font-size: 1.2rem;
      color: #ffffff;
    }

    .collapsible-card .info-card-header:hover .collapse-icon {
      color: #ffffff;
    }
  `;
  document.head.appendChild(style);
});
