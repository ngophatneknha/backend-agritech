import { Toast } from "/js/components/toast.js";
import { CustomModal } from "/js/components/modal.js";
import { CustomTable } from "/js/components/table.js";
import { DetailPanel } from "/js/components/detail.panel.js";
import { App } from "/js/config/app.config.js";

let table, modal, detailPanel;
let currentFilters = {};

// ================= KHỞI TẠO =================
const boot = () => {
  initComponents();
  renderStatsCards();
  bindEvents();
  initSearch();
};
if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", boot);
} else {
  boot();
}

// ================= DASHBOARD CARDS =================
function renderStatsCards() {
  const grid = document.getElementById("statsGrid");
  if (!grid) return;
  grid.innerHTML = `
    <div class="stat-card temp-card"><div class="stat-header"><h6 class="stat-title">Nhiệt độ trong đất</h6><i class="bi bi-thermometer-half stat-icon"></i></div><div class="stat-value"><span id="avgTemperature">--</span></div><span class="stat-unit">°C</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="tempBar" class="progress-fill" style="width:0%"></div></div></div></div>
    <div class="stat-card moisture-card"><div class="stat-header"><h6 class="stat-title">Độ ẩm trong đất</h6><i class="bi bi-droplet-half stat-icon"></i></div><div class="stat-value"><span id="avgMoisture">--</span></div><span class="stat-unit">%</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="moistureBar" class="progress-fill" style="width:0%"></div></div></div></div>
    <div class="stat-card ph-card"><div class="stat-header"><h6 class="stat-title">Độ pH</h6><i class="bi bi-bezier stat-icon"></i></div><div class="stat-value"><span id="avgPh">--</span></div><span class="stat-unit">pH</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="phBar" class="progress-fill" style="width:0%"></div></div></div></div>
    <div class="stat-card ec-card"><div class="stat-header"><h6 class="stat-title">Độ dẫn điện</h6><i class="bi bi-lightning-charge stat-icon"></i></div><div class="stat-value"><span id="avgEc">--</span></div><span class="stat-unit">µS/cm</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="ecBar" class="progress-fill" style="width:0%"></div></div></div></div>
    <div class="stat-card nito-card"><div class="stat-header"><h6 class="stat-title">Nitơ (N)</h6><i class="bi bi-droplet stat-icon"></i></div><div class="stat-value"><span id="avgN">--</span></div><span class="stat-unit">mg/kg</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="nBar" class="progress-fill" style="width:0%"></div></div></div></div>
    <div class="stat-card photpho-card"><div class="stat-header"><h6 class="stat-title">Phốt pho (P)</h6><i class="bi bi-droplet stat-icon"></i></div><div class="stat-value"><span id="avgP">--</span></div><span class="stat-unit">mg/kg</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="pBar" class="progress-fill" style="width:0%"></div></div></div></div>
    <div class="stat-card kali-card"><div class="stat-header"><h6 class="stat-title">Kali (K)</h6><i class="bi bi-droplet stat-icon"></i></div><div class="stat-value"><span id="avgK">--</span></div><span class="stat-unit">mg/kg</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="kBar" class="progress-fill" style="width:0%"></div></div></div></div>
    <div class="stat-card battery-card"><div class="stat-header"><h6 class="stat-title">Mức pin</h6><i class="bi bi-battery-half stat-icon"></i></div><div class="stat-value"><span id="avgBattery">--</span></div><span class="stat-unit">%</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="batteryBar" class="progress-fill" style="width:0%"></div></div></div></div>
    <div class="stat-card"><div class="stat-header"><h6 class="stat-title">Chất lượng đất</h6><i class="bi bi-activity stat-icon"></i></div><div class="stat-value"><span id="goodQuality">--</span></div><span class="stat-unit">%</span><div class="stat-progress mt-2"><div class="progress-bar-custom"><div id="goodBar" class="progress-fill" style="width:0%"></div></div></div></div>
  `;
}

// ================= KHỞI TẠO COMPONENTS =================
function initComponents() {
  console.log("Đang khởi tạo components...");

  detailPanel = new DetailPanel({
    wrapperId: "master-detail-wrapper",
    masterId: "masterPanel",
  });

  // Bảng: các cột quan trọng
  const columns = [
    {
      key: "sensorHistoryId",
      label: "ID",
      sortable: true,
    },
    { key: "sensorId", label: "ID Cảm biến", sortable: true },
    { key: "landPlotId", label: "ID Lô đất", sortable: true },
    { key: "domainId", label: "ID Miền", sortable: true },
    {
      key: "recordAt",
      label: "Thời gian ghi nhận",
      sortable: true,
      type: "datetime",
    },
    {
      key: "quality",
      label: "Chất lượng",
      render: (v) => {
        const colors = { GOOD: "#087443", WARNING: "#8a6d00", BAD: "#8a0033" };
        const bg = { GOOD: "#d8f5e0", WARNING: "#fff3cd", BAD: "#fde2e7" };
        const text = { GOOD: "Tốt", WARNING: "Cảnh báo", BAD: "Kém" };
        return `<span class="px-3 py-1 fw-bold rounded-5 d-block text-center"
      style="width:50%;color:${colors[v] || "#333"};background:${
          bg[v] || "#eee"
        }">${text[v] || v || "-"}</span>`;
      },
    },
    {
      key: "actions",
      label: "Chi tiết",
      sortable: false,
      render: (v, row) => {
        const payload = encodeURIComponent(JSON.stringify(row));
        return `
          <div class="align-items-end" role="group">
            <button type="button" class="btn btn-detail btn-view-detail" data-row="${payload}" title="Xem chi tiết">
              <i class="bi bi-eye"></i>
            </button>
          </div>
        `;
      },
    },
  ];

  table = new CustomTable({
    columns,
    fetchData,
    containerId: "sensorHistoryTableContainer",
    pageSize: 10,
    onEdit: (row) => openEdit(row),
    onDelete: (row) => onDelete(row.sensorHistoryId),
  });

  table.loadData();

  // Modal khởi tạo với xử lý lỗi
  try {
    modal = new CustomModal({
      modalId: "customModal",
      contentId: "customModalContent",
    });
    console.log("Modal đã được khởi tạo thành công");
  } catch (error) {
    console.error("Khởi tạo Modal thất bại:", error);
    modal = createModalAdapter(
      "sensorHistoryModal",
      "sensorHistoryModalContent",
      "sensorHistoryModalLabel"
    );
    console.log("Đang sử dụng modal adapter dự phòng");
  }
}

// ================= KHỞI TẠO SEARCH =================
function initSearch() {
  let searchType = "sensorId"; // Mặc định tìm theo ID cảm biến
  let currentSearchValue = "";

  // Tạo giao diện search
  const searchContainer = document.getElementById("search-container");
  searchContainer.innerHTML = `
    <div class="row g-3 align-items-end">
      <div class="col-md-3">
        <label class="form-label">Tìm theo ID:</label>
        <select id="searchTypeSelect" class="form-select">
          <option value="sensorId">Cảm biến</option>
          <option value="landPlotId">Lô đất</option>
          <option value="domainId">Miền</option>
          <option value="sensorHistoryId">Lịch sử</option>
        </select>
      </div>
      <div class="col-md-4">
        <label class="form-label">Từ khóa:</label>
        <input type="text" id="searchInput" class="form-control" placeholder="Nhập ID cảm biến...">
      </div>
      <div class="col-md-3">
        <label class="form-label">Chất lượng:</label>
        <select id="qualityFilter" class="form-select">
          <option value="">Tất cả</option>
          <option value="GOOD">Tốt</option>
          <option value="WARNING">Cảnh báo</option>
          <option value="BAD">Kém</option>
        </select>
      </div>
      <div class="col-md-2">
        <button type="button" id="resetBtn" class="search-btn reset-btn" title="Đặt lại">
          <i class="bi bi-arrow-clockwise"></i>
        </button>
      </div>
    </div>
  `;

  // Event handlers
  const searchTypeSelect = document.getElementById("searchTypeSelect");
  const searchInput = document.getElementById("searchInput");
  const qualityFilter = document.getElementById("qualityFilter");
  const resetBtn = document.getElementById("resetBtn");

  // Thay đổi placeholder khi đổi loại search
  searchTypeSelect.addEventListener("change", (e) => {
    searchType = e.target.value;
    const placeholders = {
      sensorId: "Nhập ID cảm biến...",
      landPlotId: "Nhập ID lô đất...",
      domainId: "Nhập ID miền...",
      sensorHistoryId: "Nhập ID lịch sử...",
    };
    searchInput.placeholder = placeholders[searchType];
    searchInput.value = ""; // Xóa input khi đổi loại
    handleSearch();
  });

  // Tìm kiếm khi nhập
  searchInput.addEventListener("input", (e) => {
    currentSearchValue = e.target.value.trim();
    handleSearch();
  });

  // Lọc theo chất lượng
  qualityFilter.addEventListener("change", handleSearch);

  // Đặt lại tất cả
  resetBtn.addEventListener("click", () => {
    searchTypeSelect.value = "sensorId";
    searchInput.value = "";
    qualityFilter.value = "";
    searchType = "sensorId";
    currentSearchValue = "";
    searchInput.placeholder = "Nhập ID cảm biến...";
    currentFilters = {};
    table.loadData(1);
  });

  function handleSearch() {
    currentFilters = {};

    if (currentSearchValue) {
      currentFilters[searchType] = currentSearchValue;
    }
    if (qualityFilter.value !== "") {
      currentFilters.quality = qualityFilter.value;
    }

    console.log("Bộ lọc hiện tại:", currentFilters);
    table.loadData(1);
  }
}

// Modal adapter dự phòng
function createModalAdapter(modalId, contentId, titleId) {
  const el = document.getElementById(modalId);
  const contentEl = document.getElementById(contentId);
  const titleEl = document.getElementById(titleId);
  let instance = null;

  function ensure() {
    if (!instance) {
      if (!window.bootstrap || !window.bootstrap.Modal) {
        throw new Error("window.bootstrap.Modal không khả dụng");
      }
      instance = new window.bootstrap.Modal(el, { backdrop: "static" });
    }
    return instance;
  }

  return {
    open({ title = "Thông tin", body = "" } = {}) {
      if (titleEl && title) titleEl.textContent = title;
      if (contentEl && body) contentEl.innerHTML = body;
      ensure().show();
    },
    close() {
      if (instance) instance.hide();
      if (contentEl) contentEl.innerHTML = "";
    },
    setContent(html) {
      if (contentEl) contentEl.innerHTML = html;
    },
  };
}

// ================= LẤY DỮ LIỆU =================
async function fetchData(page, size) {
  try {
    const params = new URLSearchParams({
      page,
      size,
      ...currentFilters,
    }).toString();
    const url = `${App.API.SENSOR_HISTORIES.ROOT()}?${params}`;
    const res = await App.api.get(url);

    let items = [],
      total = 0;
    if (res.data?.success && res.data.data) {
      items = res.data.data.content || res.data.data || [];
      total = res.data.data.totalElements ?? items.length;
    }

    updateCardsFrom(items);
    return { content: items, totalElements: total };
  } catch (err) {
    console.error(err);
    Toast.error("Không thể tải dữ liệu lịch sử cảm biến");
    return { content: [], totalElements: 0 };
  }
}

// ================= CHI TIẾT: mở panel hiển thị thông số kỹ thuật =================
function openDetail(row) {
  const html = `
    <div class="mb-3">
      <div class="d-flex justify-content-between align-items-start">
        <div>
          <h6>Lịch sử cảm biến #${row.sensorHistoryId}</h6>
          <div class="text-muted">Cảm biến ${row.sensorId} • Lô đất ${
    row.landPlotId
  } • Miền ${row.domainId}</div>
          <div class="text-muted">Ghi nhận lúc: ${row.recordAt || "-"}</div>
        </div>
        <div class="">
          <button class="btn btn-edit" onclick="editFromDetail(${JSON.stringify(
            row
          ).replace(/"/g, "&quot;")})" title="Chỉnh sửa">
            <i class="bi bi-pencil"></i>
          </button>
          <button class="btn btn-delete " onclick="deleteFromDetail(${
            row.sensorHistoryId
          })" title="Xóa">
            <i class="bi bi-trash"></i>
          </button>
        </div>
      </div>
    </div>
    <ul class="nav nav-tabs mb-3" role="tablist">
      <li class="nav-item" role="presentation">
        <button class="nav-link active" data-bs-toggle="tab" data-bs-target="#tab-tech" type="button" role="tab">Thông số kỹ thuật</button>
      </li>
      <li class="nav-item" role="presentation">
        <button class="nav-link" data-bs-toggle="tab" data-bs-target="#tab-meta" type="button" role="tab">Thông tin khác</button>
      </li>
    </ul>
    <div class="tab-content">
      <div id="tab-tech" class="tab-pane fade show active" role="tabpanel">
        <div class="row row-cols-2 row-cols-md-3 g-3">
          ${metric("Độ ẩm", `${safeNum(row.soilMoisture)} %`)}
          ${metric("Nhiệt độ", `${safeNum(row.soilTemperature)} °C`)}
          ${metric("pH", `${safeNum(row.soilPh)}`)}
          ${metric("EC", `${safeNum(row.soilEc)} dS/m`)}
          ${metric("Nitơ (N)", `${safeNum(row.nito)} mg/kg`)}
          ${metric("Phốt pho (P)", `${safeNum(row.photpho)} mg/kg`)}
          ${metric("Kali (K)", `${safeNum(row.kali)} mg/kg`)}
          ${metric("Mức pin", `${safeNum(row.batteryLevel)} %`)}
        </div>
      </div>
      <div id="tab-meta" class="tab-pane fade" role="tabpanel">
        <div class="row row-cols-2 g-3">
          ${metric("Chất lượng", `${getQualityText(row.quality)}`)}
          ${metric("Ngày tạo", `${row.createdAt || "-"}`)}
          ${metric("Người tạo", `${row.createdBy || "-"}`)}
          ${metric("Ngày cập nhật", `${row.updatedAt || "-"}`)}
          ${metric("Người cập nhật", `${row.updatedBy || "-"}`)}
        </div>
      </div>
    </div>
  `;
  detailPanel.setContent({
    header: `Chi tiết lịch sử cảm biến #${row.sensorHistoryId}`,
    body: html,
  });
}

function openEdit(row) {
  modal.open({
    title: `Cập nhật lịch sử cảm biến #${row.sensorHistoryId}`,
    body: buildForm(mapRowToForm(row)),
  });
  const form = document.getElementById("sensorHistoryForm");
  if (form) {
    form.onsubmit = null;
    form.addEventListener("submit", (e) =>
      handleUpdate(e, row.sensorHistoryId)
    );
  }
}

function mapRowToForm(row) {
  const toLocal = (s) => {
    if (!s) return "";
    return s.replace(" ", "T").slice(0, 16);
  };
  return {
    sensorId: row.sensorId,
    landPlotId: row.landPlotId,
    domainId: row.domainId,
    quality: row.quality,
    recordAt: toLocal(row.recordAt),
    soilMoisture: row.soilMoisture,
    soilTemperature: row.soilTemperature,
    soilPh: row.soilPh,
    soilEc: row.soilEc,
    nito: row.nito,
    photpho: row.photpho,
    kali: row.kali,
    batteryLevel: row.batteryLevel,
  };
}

function metric(label, value) {
  return `<div class="col"><div class="p-3 rounded-3 border" style="background:#f9f5f1">
          <div class="text-uppercase small mb-1" style="color:#7a6a58">${label}</div>
          <div class="fw-semibold">${value}</div>
        </div></div>`;
}

function safeNum(v) {
  return v == null || v === "" ? "-" : v;
}

function getQualityText(quality) {
  const qualityMap = { GOOD: "Tốt", WARNING: "Cảnh báo", BAD: "Kém" };
  return qualityMap[quality] || quality || "-";
}

// ================= CẬP NHẬT CARDS =================
function updateCardsFrom(items) {
  const n = items.length || 0;
  const avg = (arr, key) => {
    if (!arr.length) return null;
    const vals = arr.map((x) => Number(x[key])).filter(Number.isFinite);
    if (!vals.length) return null;
    return vals.reduce((a, b) => a + b, 0) / vals.length;
  };
  const goodRate = n
    ? Math.round((items.filter((x) => x.quality === "GOOD").length / n) * 100)
    : 0;
  const t = avg(items, "soilTemperature");
  const m = avg(items, "soilMoisture");
  const ph = avg(items, "soilPh");
  const ec = avg(items, "soilEc");
  const nV = avg(items, "nito");
  const pV = avg(items, "photpho");
  const kV = avg(items, "kali");
  const bat = avg(items, "batteryLevel");

  setText("goodQuality", `${goodRate}%`);
  bar("goodBar", goodRate);
  setText("avgTemperature", t != null ? `${t.toFixed(1)}°C` : "--");
  bar("tempBar", pct(t, 50));
  setText("avgMoisture", m != null ? `${m.toFixed(1)}%` : "--");
  bar("moistureBar", pct(m, 100));
  setText("avgPh", ph != null ? `${ph.toFixed(1)}` : "--");
  bar("phBar", pct(ph, 14));
  setText("avgEc", ec != null ? `${Math.round(ec)}` : "--");
  bar("ecBar", pct(Math.min(ec || 0, 2000), 2000));
  setText("avgN", nV != null ? `${Math.round(nV)}` : "--");
  bar("nBar", pct(Math.min(nV || 0, 500), 500));
  setText("avgP", pV != null ? `${Math.round(pV)}` : "--");
  bar("pBar", pct(Math.min(pV || 0, 500), 500));
  setText("avgK", kV != null ? `${Math.round(kV)}` : "--");
  bar("kBar", pct(Math.min(kV || 0, 500), 500));
  setText("avgBattery", bat != null ? `${bat.toFixed(0)}%` : "--");
  bar("batteryBar", pct(bat, 100));

  function pct(v, max) {
    if (!Number.isFinite(v)) return 0;
    return Math.max(0, Math.min(100, Math.round((v / max) * 100)));
  }
  function setText(id, txt) {
    const el = document.getElementById(id);
    if (el) el.textContent = txt;
  }
  function bar(id, p) {
    const el = document.getElementById(id);
    if (el) el.style.width = `${Math.max(0, Math.min(100, p))}%`;
  }
}

// ================= CRUD: Tạo / Xóa / Sửa =================
function bindEvents() {
  console.log("Đang gắn kết events...");

  const btnCreate = document.getElementById("btnCreateSensorHistory");
  if (btnCreate) {
    btnCreate.addEventListener("click", (e) => {
      e.preventDefault();
      openCreate();
    });
  }

  // Delegation: click vào các nút action trong bảng
  document.addEventListener("click", (e) => {
    // Xem chi tiết
    if (e.target.closest(".btn-view-detail")) {
      e.preventDefault();
      const btn = e.target.closest(".btn-view-detail");
      try {
        const row = JSON.parse(
          decodeURIComponent(btn.getAttribute("data-row"))
        );
        openDetail(row);
      } catch (err) {
        console.error("Lỗi phân tích dữ liệu hàng để xem chi tiết", err);
      }
    }

    // Chỉnh sửa
    if (e.target.closest(".btn-edit")) {
      e.preventDefault();
      const btn = e.target.closest(".btn-edit");
      try {
        const row = JSON.parse(
          decodeURIComponent(btn.getAttribute("data-row"))
        );
        openEdit(row);
      } catch (err) {
        console.error("Lỗi phân tích dữ liệu hàng để chỉnh sửa", err);
      }
    }

    // Xóa
    if (e.target.closest(".btn-delete")) {
      e.preventDefault();
      const btn = e.target.closest(".btn-delete");
      const id = btn.getAttribute("data-id");
      if (id) onDelete(id);
    }
  });
}

function openCreate() {
  console.log("Đang mở modal tạo...");

  if (!modal) {
    console.error("Modal chưa được khởi tạo!");
    return;
  }

  try {
    modal.open({ title: "Tạo lịch sử cảm biến", body: buildForm() });
    console.log("Modal tạo đã được mở");

    setTimeout(() => {
      const form = document.getElementById("sensorHistoryForm");
      if (form) {
        form.onsubmit = null;
        form.addEventListener("submit", handleCreate);
        console.log("Đã thêm event listener cho form");
      } else {
        console.error("Form không tìm thấy sau khi modal mở");
      }
    }, 100);
  } catch (error) {
    console.error("Lỗi mở modal:", error);
  }
}

function buildForm(data = {}) {
  return `
    <form id="sensorHistoryForm">
      <!-- Thông tin cơ bản -->
      <div class="row">
        <div class="col-md-4 mb-3"><label class="form-label">ID cảm biến</label><input type="number" class="form-control" name="sensorId" required value="${
          data.sensorId ?? ""
        }"></div>
        <div class="col-md-4 mb-3"><label class="form-label">ID lô đất</label><input type="number" class="form-control" name="landPlotId" required value="${
          data.landPlotId ?? ""
        }"></div>
        <div class="col-md-4 mb-3"><label class="form-label">ID miền</label><input type="number" class="form-control" name="domainId" required value="${
          data.domainId ?? ""
        }"></div>
      </div>
      <div class="row">
        <div class="col-md-6 mb-3"><label class="form-label">Ngày ghi nhận</label><input type="datetime-local" class="form-control" name="recordAt" required value="${
          data.recordAt ?? ""
        }"></div>
        <div class="col-md-6 mb-3"><label class="form-label">Chất lượng</label>
          <select class="form-select" name="quality" required>
            <option value="">Chọn chất lượng</option>
            <option value="GOOD" ${
              data.quality === "GOOD" ? "selected" : ""
            }>Tốt</option>
            <option value="WARNING" ${
              data.quality === "WARNING" ? "selected" : ""
            }>Cảnh báo</option>
            <option value="BAD" ${
              data.quality === "BAD" ? "selected" : ""
            }>Kém</option>
          </select>
        </div>
      </div>
      
      <!-- Thông số kỹ thuật -->
      <hr class="my-4">
      <h6 class="text-primary mb-3">Thông số kỹ thuật</h6>
      <div class="row">
        <div class="col-md-4 mb-3">
          <label class="form-label">Độ ẩm (%)</label>
          <input type="number" step="0.1" class="form-control" name="soilMoisture" value="${
            data.soilMoisture ?? ""
          }">
        </div>
        <div class="col-md-4 mb-3">
          <label class="form-label">Nhiệt độ (°C)</label>
          <input type="number" step="0.1" class="form-control" name="soilTemperature" value="${
            data.soilTemperature ?? ""
          }">
        </div>
        <div class="col-md-4 mb-3">
          <label class="form-label">Độ pH</label>
          <input type="number" step="0.1" class="form-control" name="soilPh" value="${
            data.soilPh ?? ""
          }">
        </div>
      </div>
      <div class="row">
        <div class="col-md-4 mb-3">
          <label class="form-label">Độ dẫn điện (dS/m)</label>
          <input type="number" step="0.1" class="form-control" name="soilEc" value="${
            data.soilEc ?? ""
          }">
        </div>
        <div class="col-md-4 mb-3">
          <label class="form-label">Nitơ (N) mg/kg</label>
          <input type="number" step="0.1" class="form-control" name="nito" value="${
            data.nito ?? ""
          }">
        </div>
        <div class="col-md-4 mb-3">
          <label class="form-label">Phốt pho (P) mg/kg</label>
          <input type="number" step="0.1" class="form-control" name="photpho" value="${
            data.photpho ?? ""
          }">
        </div>
      </div>
      <div class="row">
        <div class="col-md-4 mb-3">
          <label class="form-label">Kali (K) mg/kg</label>
          <input type="number" step="0.1" class="form-control" name="kali" value="${
            data.kali ?? ""
          }">
        </div>
        <div class="col-md-4 mb-3">
          <label class="form-label">Mức pin (%)</label>
          <input type="number" step="0.1" class="form-control" name="batteryLevel" value="${
            data.batteryLevel ?? ""
          }">
        </div>
        <div class="col-md-4 mb-3">
          <!-- Cột trống để căn chỉnh -->
        </div>
      </div>
      
      <div class="text-end">
        <button type="button" class="btn btn-secondary me-2" data-bs-dismiss="modal">Hủy</button>
        <button type="submit" class="btn btn-primary">Lưu</button>
      </div>
    </form>`;
}

async function handleCreate(e) {
  e.preventDefault();

  const btn = e.submitter;
  if (btn) btn.disabled = true;

  try {
    const fd = new FormData(e.target);
    const recordAtRaw = fd.get("recordAt") || "";

    const payload = {
      sensorId: Number(fd.get("sensorId")),
      landPlotId: Number(fd.get("landPlotId")),
      domainId: Number(fd.get("domainId")),
      quality: fd.get("quality") || "",
      recordAt: recordAtRaw
        ? recordAtRaw.replace("T", " ") +
          (recordAtRaw.length === 16 ? ":00" : "")
        : "",
      // Thêm các trường thông số kỹ thuật
      soilMoisture: fd.get("soilMoisture")
        ? Number(fd.get("soilMoisture"))
        : null,
      soilTemperature: fd.get("soilTemperature")
        ? Number(fd.get("soilTemperature"))
        : null,
      soilPh: fd.get("soilPh") ? Number(fd.get("soilPh")) : null,
      soilEc: fd.get("soilEc") ? Number(fd.get("soilEc")) : null,
      nito: fd.get("nito") ? Number(fd.get("nito")) : null,
      photpho: fd.get("photpho") ? Number(fd.get("photpho")) : null,
      kali: fd.get("kali") ? Number(fd.get("kali")) : null,
      batteryLevel: fd.get("batteryLevel")
        ? Number(fd.get("batteryLevel"))
        : null,
    };

    const res = await App.api.post(`/sensor-history`, payload);
    if (!res?.data?.success)
      throw new Error(res?.data?.message || "Tạo thất bại");

    Toast.success("Tạo lịch sử cảm biến thành công");
    modal.close();
    table.loadData();
  } catch (err) {
    console.error(err);
    const msg = err?.response?.data?.message || err.message || "Có lỗi xảy ra";
    Toast.error(msg);
  } finally {
    if (btn) btn.disabled = false;
  }
}

async function handleUpdate(e, id) {
  e.preventDefault();
  const btn = e.submitter;
  if (btn) btn.disabled = true;
  try {
    const fd = new FormData(e.target);
    const recordAtRaw = fd.get("recordAt") || "";
    const payload = {
      sensorId: Number(fd.get("sensorId")),
      landPlotId: Number(fd.get("landPlotId")),
      domainId: Number(fd.get("domainId")),
      quality: fd.get("quality") || "",
      recordAt: recordAtRaw
        ? recordAtRaw.replace("T", " ") +
          (recordAtRaw.length === 16 ? ":00" : "")
        : "",
      // Thêm các trường thông số kỹ thuật
      soilMoisture: fd.get("soilMoisture")
        ? Number(fd.get("soilMoisture"))
        : null,
      soilTemperature: fd.get("soilTemperature")
        ? Number(fd.get("soilTemperature"))
        : null,
      soilPh: fd.get("soilPh") ? Number(fd.get("soilPh")) : null,
      soilEc: fd.get("soilEc") ? Number(fd.get("soilEc")) : null,
      nito: fd.get("nito") ? Number(fd.get("nito")) : null,
      photpho: fd.get("photpho") ? Number(fd.get("photpho")) : null,
      kali: fd.get("kali") ? Number(fd.get("kali")) : null,
      batteryLevel: fd.get("batteryLevel")
        ? Number(fd.get("batteryLevel"))
        : null,
    };
    const res = await App.api.put(`/sensor-history/${id}`, payload);
    if (!res?.data?.success)
      throw new Error(res?.data?.message || "Cập nhật thất bại");
    Toast.success("Cập nhật lịch sử cảm biến thành công");
    modal.close();
    table.loadData();
  } catch (err) {
    console.error(err);
    Toast.error(err?.response?.data?.message || err.message || "Có lỗi xảy ra");
  } finally {
    if (btn) btn.disabled = false;
  }
}

async function onDelete(id) {
  if (!confirm("Xác nhận xóa bản ghi này?")) return;
  try {
    const res = await App.api.delete(`/sensor-history/${id}`);
    if (!res?.data?.success)
      throw new Error(res?.data?.message || "Xóa thất bại");
    Toast.success("Xóa thành công");
    table.loadData();
  } catch (err) {
    console.error(err);
    Toast.error(err?.response?.data?.message || err.message || "Có lỗi xảy ra");
  }
}

// Functions cho detail panel
window.editFromDetail = (rowData) => {
  try {
    const row =
      typeof rowData === "string"
        ? JSON.parse(rowData.replace(/&quot;/g, '"'))
        : rowData;
    // Đóng detail panel trước khi mở modal edit
    detailPanel.close();
    // Mở modal edit
    openEdit(row);
  } catch (e) {
    console.error("Lỗi phân tích dữ liệu hàng cho editFromDetail:", e);
  }
};

window.deleteFromDetail = (id) => {
  if (confirm("Xác nhận xóa bản ghi này?")) {
    onDelete(id);
    // Đóng detail panel sau khi xóa
    detailPanel.close();
  }
};

window.deleteRecord = onDelete;
