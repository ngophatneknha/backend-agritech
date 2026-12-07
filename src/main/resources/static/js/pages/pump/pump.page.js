/**
 * QUẢN LÝ MÁY BƠM
 * Flow:
 * 1. Tạo pump qua Modal (tên, domain, mode, thời gian)
 * 2. Sau khi tạo xong -> Mở Detail Panel để cập nhật thông tin
 * 3. Detail Panel cho phép sửa thông tin pump
 */

import { CustomTable } from "/js/components/table.js";
import { DetailPanel } from "/js/components/detail.panel.js";
import { Toast } from "/js/components/toast.js";
import { SearchInput } from "/js/components/search.input.js";
import { CustomModal } from "/js/components/modal.js";
import { AppV2 } from "/js/config/app.config.v2.js";

let currentFilters = {};
let debounceTimer = null;
let customModal = null;

// Utility Functions
const Utils = {
  statusBadge: (isActive) => {
    return isActive
      ? `<span style="color:#087443;background:#d8f5e0" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Hoạt động</span>`
      : `<span style="color:#8a0033;background:#fde2e7" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Ngừng hoạt động</span>`;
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

  safeValue: (v) => (v == null || v === "" ? "-" : v),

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
          picker.dates.setValue(tempusDominus.DateTime.convert(date));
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
      key: "codeIotPump",
      label: "Mã máy bơm",
      render: (_, row) => Utils.safeValue(row.codeIotPump),
    },
    {
      key: "pumpName",
      label: "Tên máy bơm",
      render: (_, row) => Utils.safeValue(row.pumpName),
    },
    {
      key: "idDomain",
      label: "Domain",
      render: (_, row) => Utils.safeValue(row.idDomain),
    },
    {
      key: "pumpMode",
      label: "Chế độ",
      render: (_, row) => Utils.modeBadge(row.pumpMode),
    },
    {
      key: "startTime",
      label: "Thời gian bắt đầu",
      render: (_, row) => Utils.formatDateTime(row.startTime),
    },
    {
      key: "endTime",
      label: "Thời gian kết thúc",
      render: (_, row) => Utils.formatDateTime(row.endTime),
    },
    {
      key: "isActive",
      label: "Trạng thái",
      render: (_, row) => Utils.statusBadge(row.isActive),
    },
  ],

  async fetchData(page, size) {
    try {
      const params = new URLSearchParams({
        page,
        size,
        ...currentFilters,
      }).toString();
      const res = await AppV2.api.get(`/pumps?${params}`);
      console.log("resp pump", res);

      return res.data?.success && res.data.data
        ? {
            content: res.data.data.content,
            totalElements: res.data.data.totalElements,
          }
        : { content: [], totalElements: 0 };
    } catch (error) {
      console.error("Error fetching pumps:", error);
      Toast.error("Không thể tải dữ liệu máy bơm");
      return { content: [], totalElements: 0 };
    }
  },
};

// Modal Manager
const ModalManager = {
  /**
   * Lấy Danh sách Vùng trồng để chọn
   */
  async fetchDomains() {
    try {
      const res = await AppV2.api.get(
        AppV2.API.DOMAINS.LIST("page=1&size=1000"),
      );
      if (res.data?.success && res.data.data?.content) {
        return res.data.data.content;
      }
      return [];
    } catch (error) {
      console.error("Error fetching domains:", error);
      return [];
    }
  },

  /**
   * Tạo và hiển thị modal tạo pump
   */
  async showCreateModal(onSuccess) {
    const domains = await this.fetchDomains();

    const modalHtml = `
      <form id="createPumpForm">
        <div class="mb-3">
          <label class="form-label">Tên máy bơm <span class="text-danger">*</span></label>
          <input type="text" name="pumpName" class="form-control" required>
        </div>

        <div class="mb-3">
          <label class="form-label">Domain <span class="text-danger">*</span></label>
          <select name="idDomain" class="form-control" required>
            <option value="">-- Chọn domain --</option>
            ${domains
              .map(
                (d) =>
                  `<option value="${d.domain.codeIotDomain}">${d.domain.name} (${d.domain.codeIotDomain})</option>`,
              )
              .join("")}
          </select>
        </div>

        <div class="mb-3">
          <label class="form-label">Chế độ</label>
          <select name="pumpMode" id="createPumpModeSelect" class="form-control">
            <option value="true">Tự động</option>
            <option value="false">Thủ công</option>
          </select>
        </div>

        <div class="mb-3" id="createStartTimeField" style="display: block;">
          <label class="form-label">Thời gian bắt đầu</label>
          <input type="text" id="createStartTime" name="startTime" class="form-control" placeholder="Chọn thời gian...">
        </div>

        <div class="mb-3" id="createEndTimeField" style="display: block;">
          <label class="form-label">Thời gian kết thúc</label>
          <input type="text" id="createEndTime" name="endTime" class="form-control" placeholder="Chọn thời gian...">
        </div>

        <div class="mb-3" id="createStatusField" style="display: none;">
          <label class="form-label">Trạng thái</label>
          <select name="isActive" class="form-control">
            <option value="true">Hoạt động</option>
            <option value="false">Ngừng hoạt động</option>
          </select>
        </div>

        <div class="d-flex justify-content-end gap-2">
          <button type="button" class="btn btn-secondary" id="cancelCreateBtn">Hủy</button>
          <button type="submit" class="btn btn-success" id="submitCreateBtn">Tạo</button>
        </div>
      </form>`;

    customModal.open({
      title: "Tạo mới máy bơm",
      body: modalHtml,
    });

    this.attachCreateModalEvents(onSuccess);
  },

  /**
   * Attach events cho modal tạo pump
   */
  attachCreateModalEvents(onSuccess) {
    const form = document.getElementById("createPumpForm");
    const submitBtn = document.getElementById("submitCreateBtn");
    const cancelBtn = document.getElementById("cancelCreateBtn");

    // Initialize DateTime Pickers
    const startTimePicker = Utils.initDateTimePicker("createStartTime");
    const endTimePicker = Utils.initDateTimePicker("createEndTime");

    // Toggle fields based on pump mode in create modal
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
        if (!value || value.trim() === "") return null;
        const trimmed = value.trim();
        // Tempus Dominus returns "YYYY-MM-DD HH:mm:ss", convert to "YYYY-MM-DDTHH:mm:ss"
        const formatted = trimmed.replace(" ", "T");
        // Ensure seconds are present (append :00 if missing)
        if (formatted.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/)) {
          return formatted + ":00";
        }
        return formatted;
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

          // Callback with created pump
          if (onSuccess) onSuccess(res.data.data);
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
};

// Pump Detail Panel
const PumpDetail = {
  /**
   * Mở detail panel với form sửa pump
   */
  async openDetailPanel(detailPanel, idPump, table) {
    try {
      // Fetch pump details
      const res = await AppV2.api.get(`/pumps/${idPump}`);
      console.log(res);

      if (res.data.success === false) {
        Toast.error("Không thể tải API thông tin máy bơm");
        return;
      }

      const pump = res.data.data;

      // Fetch domains for select
      const domains = await ModalManager.fetchDomains();

      // Format datetime for input (YYYY-MM-DD HH:mm:ss)
      const formatForInput = (dateTime) => {
        if (!dateTime) return "";
        const date = new Date(dateTime);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");
        const hours = String(date.getHours()).padStart(2, "0");
        const minutes = String(date.getMinutes()).padStart(2, "0");
        const seconds = String(date.getSeconds()).padStart(2, "0");
        return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
      };

      const html = `
        <form id="editPumpForm">
          <!-- Card: Thông tin máy bơm -->
          <div class="info-card mb-4">
            <div class="info-card-header">
              <i class="bi bi-water"></i>
              <span>Thông tin máy bơm</span>
            </div>
            <div class="info-card-body">
              <div class="row g-3">
                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-upc-scan"></i> Mã máy bơm
                    </label>
                    <input type="text" class="form-control-custom" name="codeIotPump" value="${
                      pump.codeIotPump || ""
                    }" readonly>
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-water"></i> Tên máy bơm <span class="text-danger">*</span>
                    </label>
                    <input type="text" name="pumpName" class="form-control-custom" value="${
                      pump.pumpName || ""
                    }" required>
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-database"></i> Domain <span class="text-danger">*</span>
                    </label>
                    <select name="idDomain" class="form-control" style="background-color: white;" required>
                      ${domains
                        .map(
                          (d) =>
                            `<option value="${d.domain.codeIotDomain}" ${
                              d.domain.codeIotDomain === pump.idDomain
                                ? "selected"
                                : ""
                            }>${d.domain.name} (${
                              d.domain.codeIotDomain
                            })</option>`,
                        )
                        .join("")}
                    </select>
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-gear"></i> Chế độ
                    </label>
                    <select name="pumpMode" id="pumpModeSelect" class="form-control" style="background-color: white;">
                      <option value="true" ${
                        pump.pumpMode ? "selected" : ""
                      }>Tự động</option>
                      <option value="false" ${
                        !pump.pumpMode ? "selected" : ""
                      }>Thủ công</option>
                    </select>
                  </div>
                </div>

                <div class="col-md-6" id="startTimeField" style="display: ${
                  pump.pumpMode ? "block" : "none"
                };">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-clock"></i> Thời gian bắt đầu
                    </label>
                    <input type="text" id="editStartTime" name="startTime" class="form-control-custom" value="${formatForInput(
                      pump.startTime,
                    )}" placeholder="Chọn thời gian...">
                  </div>
                </div>

                <div class="col-md-6" id="endTimeField" style="display: ${
                  pump.pumpMode ? "block" : "none"
                };">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-clock-history"></i> Thời gian kết thúc
                    </label>
                    <input type="text" id="editEndTime" name="endTime" class="form-control-custom" value="${formatForInput(
                      pump.endTime,
                    )}" placeholder="Chọn thời gian...">
                  </div>
                </div>

                <div class="col-md-6" id="statusField" style="display: ${
                  !pump.pumpMode ? "block" : "none"
                };">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-toggle-on"></i> Trạng thái
                    </label>
                    <select name="isActive" class="form-control" style="background-color: white;">
                      <option value="true" ${
                        pump.isActive ? "selected" : ""
                      }>Hoạt động</option>
                      <option value="false" ${
                        !pump.isActive ? "selected" : ""
                      }>Ngừng hoạt động</option>
                    </select>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Actions -->
          <div class="d-flex justify-content-between gap-2">
            <div class="d-flex gap-2">
              <button type="button" class="btn btn-secondary" id="cancelEditBtn">Hủy</button>
              <button type="submit" class="btn btn-success" id="submitEditBtn">
                <i class="bi bi-check-lg"></i> Lưu
              </button>
            </div>
          </div>
        </form>`;

      detailPanel.setContent({
        header: "Chi tiết máy bơm",
        body: html,
      });

      this.attachDetailPanelEvents(detailPanel, idPump, table, pump);
    } catch (error) {
      console.error("Error loading pump details:", error);
      Toast.error("Không thể tải giao diện thông tin máy bơm");
    }
  },

  /**
   * Attach events cho detail panel
   */
  attachDetailPanelEvents(detailPanel, idPump, table, pump) {
    const form = document.getElementById("editPumpForm");
    const submitBtn = document.getElementById("submitEditBtn");
    const cancelBtn = document.getElementById("cancelEditBtn");

    // Initialize DateTime Pickers with initial values
    const startTimePicker = Utils.initDateTimePicker(
      "editStartTime",
      pump.startTime,
    );
    const endTimePicker = Utils.initDateTimePicker("editEndTime", pump.endTime);

    // Toggle fields based on pump mode
    const pumpModeSelect = document.getElementById("pumpModeSelect");
    const startTimeField = document.getElementById("startTimeField");
    const endTimeField = document.getElementById("endTimeField");
    const statusField = document.getElementById("statusField");

    pumpModeSelect.addEventListener("change", function () {
      const isAutomatic = this.value === "true";
      startTimeField.style.display = isAutomatic ? "block" : "none";
      endTimeField.style.display = isAutomatic ? "block" : "none";
      statusField.style.display = isAutomatic ? "none" : "block";
    });

    // Cancel button
    cancelBtn.onclick = () => detailPanel.close();

    // Submit form
    form.onsubmit = async (e) => {
      e.preventDefault();

      const formData = new FormData(form);

      // Helper function to format datetime for backend (ISO 8601: yyyy-MM-dd'T'HH:mm:ss)
      const formatDateTime = (value) => {
        if (!value || value.trim() === "") return null;
        const trimmed = value.trim();
        // Tempus Dominus returns "YYYY-MM-DD HH:mm:ss", convert to "YYYY-MM-DDTHH:mm:ss"
        return trimmed.replace(" ", "T");
      };

      const pumpMode = formData.get("pumpMode") === "true";
      const data = {
        codeIotPump: formData.get("codeIotPump"),
        pumpName: formData.get("pumpName"),
        idDomain: formData.get("idDomain"),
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
        submitBtn.innerHTML =
          '<span class="spinner-border spinner-border-sm"></span> Đang lưu...';

        const res = await AppV2.api.put(`/pumps/${idPump}`, data);

        if (res.data?.success) {
          Toast.success("Cập nhật máy bơm thành công");
          detailPanel.close();
          table.loadData();
        } else {
          Toast.error(res.data?.message || "Cập nhật máy bơm thất bại");
        }
      } catch (error) {
        console.error("Error updating pump:", error);
        Toast.error("Lỗi khi cập nhật máy bơm");
      } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = '<i class="bi bi-check-lg"></i> Lưu';
      }
    };
  },
};

// Initialize Page
document.addEventListener("DOMContentLoaded", async () => {
  // Initialize modal
  customModal = new CustomModal({
    modalId: "customModal",
    contentId: "customModalContent",
    width: "70vw",
  });

  // Initialize detail panel
  const detailPanel = new DetailPanel({
    wrapperId: "master-detail-wrapper",
    masterId: "masterPanel",
  });

  // Initialize table
  const table = new CustomTable({
    ...tableConfig,
    containerId: "pumpTableContainer",
    pageSize: 10,

    onEdit: async (pump) => {
      await PumpDetail.openDetailPanel(detailPanel, pump.idPump, table);
    },

    onDelete: async (pump) => {
      if (!confirm(`Xác nhận xóa máy bơm "${pump.pumpName}"?`)) return;

      try {
        const res = await AppV2.api.delete(`/pumps/${pump.idPump}`);
        if (res.data?.success) {
          Toast.success("Xóa máy bơm thành công");
          table.loadData();
        } else {
          Toast.error(res.data?.message || "Xóa máy bơm thất bại");
        }
      } catch (error) {
        console.error("Error deleting pump:", error);
        Toast.error("Lỗi khi xóa máy bơm");
      }
    },
  });

  // Initialize search
  const searchInput = new SearchInput({
    containerId: "search-container",
    onChange: (values) => {
      currentFilters = {};
      if (values.searchPump?.trim()) {
        currentFilters.iotCodePump = values.searchPump.trim();
      }
      if (values.searchDomain?.trim()) {
        currentFilters.iotCodeDomain = values.searchDomain.trim();
      }
      table.loadData(1);
    },
  });

  searchInput.addTextInput({
    id: "searchPump",
    placeholder: "Tìm kiếm mã máy bơm...",
  });

  searchInput.addTextInput({
    id: "searchDomain",
    placeholder: "Tìm kiếm Mã Vùng trồng...",
  });

  // Create button handler
  document.getElementById("btnCreatePump").addEventListener("click", () => {
    ModalManager.showCreateModal((createdPumpId) => {
      table.loadData();
      // Optionally open detail panel for the newly created pump
      if (createdPumpId) {
        setTimeout(() => {
          PumpDetail.openDetailPanel(detailPanel, createdPumpId, table);
        }, 500);
      }
    });
  });

  // Initial load
  table.loadData();
});
