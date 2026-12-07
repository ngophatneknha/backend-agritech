/**
 * QUẢN LÝ LÔ ĐẤT
 * File này xử lý toàn bộ chức năng CRUD cho land plots
 * Components:
 * - DetailPanel: Panel chi tiết để edit
 * - CustomTable: Bảng dữ liệu với phân trang
 * - Toast: Thông báo popup
 * - SearchInput: Tìm kiếm nâng cao
 */

import { DetailPanel } from "/js/components/detail.panel.js";
import { CustomTable } from "/js/components/table.js";
import { App } from "/js/config/app.config.js";
import { CustomModal } from "/js/components/modal.js";
import { Toast } from "/js/components/toast.js";
import { SearchInput } from "/js/components/search.input.js";

let currentFilters = {};

// Utility Functions
const Utils = {
  formatDate(dateStr) {
    if (!dateStr) return "Chưa có";
    const date = new Date(dateStr);
    return date.toLocaleDateString("vi-VN");
  },

  formatStatus(status) {
    return status
      ? '<span class="detail-badge success">Hoạt động</span>'
      : '<span class="detail-badge warning">Không hoạt động</span>';
  },

  safeValue(v, defaultVal = "Chưa có") {
    return v ?? defaultVal;
  },

  formatCoordinate(lat, lng) {
    if (!lat || !lng) return "Chưa xác định";
    return `${lat}, ${lng}`;
  },
};

// Table Configuration
const tableConfig = {
  columns: [
    { key: "codeIotLandplot", label: "Mã lô đất" },
    { key: "name", label: "Tên lô đất" },
    { key: "area", label: "Diện tích" },
    { key: "soilType", label: "Loại đất" },
    { key: "latitude", label: "Vĩ độ" },
    { key: "longitude", label: "Kinh độ" },
    { key: "domainName", label: "Tên Vùng trồng" },
    { key: "phoneNumber", label: "Số điện thoại" },
  ],

  async fetchData(page, size) {
    try {
      const params = new URLSearchParams({
        page,
        size,
        ...currentFilters,
      }).toString();
      const url = `${App.API.LANDPLOTS.ROOT()}/search?${params}`;
      console.log("Fetching URL:", url);

      const res = await App.api.get(url);
      return res.data?.success && res.data.data
        ? {
            content: res.data.data.content,
            totalElements: res.data.data.totalElements,
          }
        : { content: [], totalElements: 0 };
    } catch (error) {
      console.error("Error fetching land plots:", error);
      Toast.error("Không thể tải dữ liệu lô đất");
      return { content: [], totalElements: 0 };
    }
  },
};

// LandPlot Detail Handlers
const LandPlotDetail = {
  async openEditPanel(detailPanel, landplot, table) {
    try {
      if (detailPanel.panels.length > 0) {
        detailPanel.closeLast();
      }

      const domainInfo = await this.fetchDomainInfo(landplot.landPlotId);
      const editHtml = this.buildEditForm(landplot, domainInfo);
      const panel = detailPanel.setContent({
        header: "Cập nhật Lô Đất",
        body: editHtml,
      });

      this.attachEditFormEvents(detailPanel, panel, landplot, table);
      await this.attachDomainDetailEvents(detailPanel, domainInfo);
    } catch (error) {
      console.error("Error opening edit panel:", error);
      Toast.error("Không thể mở form cập nhật lô đất");
    }
  },

  async fetchDomainInfo(landPlotId) {
    try {
      const domainResp = await App.api.get(
        App.API.LANDPLOTS.GET_DOMAIN_BY_ID(landPlotId),
      );
      return domainResp.data?.success && domainResp.data.data
        ? domainResp.data.data
        : null;
    } catch (error) {
      console.error("Error fetching domain info:", error);
      return null;
    }
  },

  buildEditForm(landplot, domainInfo) {
    return `
      <form id="editLandPlotForm" class="row">
        <input type="hidden" name="domainId" value="${landplot.domainId}">
        <input type="hidden" name="userId" value="${landplot.userId}">

        <div class="col-md-6 mb-3">
          <label class="form-label">Tên lô đất</label>
          <input type="text" name="name" class="form-control" value="${
            landplot.name
          }" required>
        </div>
        
        <div class="col-md-6 mb-3">
          <label class="form-label">Diện tích</label>
          <input type="number" name="area" class="form-control" value="${
            landplot.area
          }" required>
        </div>

        <div class="col-md-6 mb-3">
          <label class="form-label">Kinh độ</label>
          <input type="number" step="0.000001" name="longitude" class="form-control" value="${
            landplot.longitude
          }" required>
        </div>

        <div class="col-md-6 mb-3">
          <label class="form-label">Vĩ độ</label>
          <input type="number" step="0.000001" name="latitude" class="form-control" value="${
            landplot.latitude
          }" required>
        </div>

        <div class="col-md-6 mb-3">
                  <label class="form-label">Loại đất</label>
                  <input type="text" name="soilType" class="form-control" value="${
                    landplot.soilType
                  }" required>
        </div>
        
        <div class="col-md-6 mb-3">
          <label class="form-label">Tên Vùng trồng</label>
          <input type="text" name="domainName" class="form-control" value="${
            landplot.domainName
          }" readonly>
        </div>

        <div class="col-md-6 mb-3">
          <label class="form-label">Tên người dùng</label>
          <input type="text" name="userName" class="form-control" value="${
            landplot.userName
          }" readonly>
        </div>

        <div class="col-12 d-flex justify-content-end mb-2">
          <button type="submit" class="btn btn-primary me-2">Lưu</button>
          <button type="button" class="btn btn-secondary" id="cancelBtn">Hủy</button>
        </div>
      </form>

      <h5 class="mt-3">Thông tin Vùng trồng</h5>
      <div class="table-wrapper">
        <table class="custom-table">
          <thead>
            <tr>
              <th>Tên</th>
              <th>Mô tả</th>
              <th>Mã IoT</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            ${this.buildDomainRow(domainInfo)}
          </tbody>
        </table>
      </div>`;
  },

  buildDomainRow(domainInfo) {
    if (!domainInfo) {
      return `
        <tr>
          <td colspan="4" class="text-center" style="font-style: italic; color:#a68a72;">
            Không tìm thấy Domain cho lô đất này
          </td>
        </tr>`;
    }

    return `
      <tr>
        <td>${Utils.safeValue(domainInfo.name, "")}</td>
        <td>${Utils.safeValue(domainInfo.description, "")}</td>
        <td>${Utils.safeValue(domainInfo.codeIotDomain, "")}</td>
        <td class="td-action">
          <button class="btn btn-info-circle btnViewDomainDetail" title="Xem Domain">i</button>
        </td>
      </tr>`;
  },

  attachEditFormEvents(detailPanel, panel, landplot, table) {
    // Handle submit
    panel.querySelector("#editLandPlotForm").onsubmit = async (e) => {
      e.preventDefault();
      const formData = Object.fromEntries(new FormData(e.target).entries());
      formData.domainId = parseInt(formData.domainId, 10);
      formData.userId = parseInt(formData.userId, 10);

      try {
        const res = await App.api.put(
          App.API.LANDPLOTS.BY_ID(landplot.landPlotId),
          formData,
        );

        if (res?.data?.success) {
          Toast.success(res?.data?.message || "Cập nhật thành công!");
          detailPanel.close(panel);
          table.loadData();
        } else {
          Toast.error(res?.data?.message || "Cập nhật thất bại!");
        }
      } catch (err) {
        const msg =
          err?.response?.data?.message || "Có lỗi khi cập nhật Lô Đất!";
        console.error("Update error:", err);
        Toast.error(msg);
      }
    };

    // Handle cancel
    panel.querySelector("#cancelBtn").onclick = () => detailPanel.close(panel);
  },

  async attachDomainDetailEvents(detailPanel, domainInfo) {
    if (!domainInfo) return;

    const btnViewDomainDetail = document.querySelector(".btnViewDomainDetail");
    if (!btnViewDomainDetail) return;

    const sensorsData = await this.fetchSensors(domainInfo.domainId);

    btnViewDomainDetail.onclick = () => {
      this.showDomainDetail(detailPanel, domainInfo, sensorsData);
    };
  },

  async fetchSensors(domainId) {
    try {
      const res = await App.api.get(
        App.API.DOMAINS.GET_SENSORS_BY_DOMAINS(domainId),
      );
      return res.data?.success && res.data.data ? res.data.data : [];
    } catch (error) {
      console.error("Error fetching sensors:", error);
      return [];
    }
  },

  showDomainDetail(detailPanel, domainInfo, sensorsData) {
    // Đóng panel chi tiết cũ nếu có
    if (detailPanel.panels.length > 0) {
      const lastPanel = detailPanel.panels[detailPanel.panels.length - 1];
      if (lastPanel.dataset.type === "domainDetail") {
        detailPanel.close(lastPanel);
      }
    }

    const detailHtml = this.buildDomainDetailHtml(domainInfo, sensorsData);
    const domainPanel = detailPanel.open({
      header: `Chi tiết Vùng trồng: ${domainInfo.name ?? ""}`,
      body: detailHtml,
    });
    domainPanel.dataset.type = "domainDetail";

    this.attachSensorViewEvents(domainPanel);
  },

  buildDomainDetailHtml(domainInfo, sensorsData) {
    return `
      <div class="detail-fade-in">
        <!-- Domain Info Card -->
        <div class="detail-card">
          <div class="detail-card-header">
            <i class="bi bi-hdd-network"></i>
            <h5 class="detail-card-title">Thông tin Vùng trồng</h5>
          </div>
          <div class="detail-card-body">
            <div class="detail-info-item">
              <span class="detail-info-label">ID:</span>
              <span class="detail-info-value">${domainInfo.domainId ?? ""}</span>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">Tên:</span>
              <span class="detail-info-value primary">${domainInfo.name ?? ""}</span>
            </div>
            <div class="detail-info-item">
              <span class="detail-info-label">Mã IoT:</span>
              <span class="detail-info-value"><code>${domainInfo.codeIotDomain ?? ""}</code></span>
            </div>
          </div>
        </div>

        <!-- Sensors List Card -->
        <div class="detail-card">
          <div class="detail-card-header">
            <i class="bi bi-cpu"></i>
            <h5 class="detail-card-title">Danh sách Cảm biến</h5>
            <span class="detail-badge info ms-auto">${sensorsData.length} cảm biến</span>
          </div>
          <div class="detail-card-body" style="padding: 0;">
            ${this.buildSensorsTable(sensorsData)}
          </div>
        </div>
      </div>`;
  },

  buildSensorsTable(sensorsData) {
    if (sensorsData.length === 0) {
      return `
        <div style="padding: 2rem; text-align: center;">
          <i class="bi bi-inbox" style="font-size: 2.5rem; color: #a68a72;"></i>
          <p style="margin-top: 1rem; margin-bottom: 0; color: #a68a72; font-style: italic;">
            Không có cảm biến nào trong domain này
          </p>
        </div>`;
    }

    return `
      <div class="table-wrapper">
        <table class="custom-table">
          <thead>
            <tr>
              <th style="width: 60px;">ID</th>
              <th>Mã cảm biến</th>
              <th>Ngày lắp đặt</th>
              <th>Trạng thái</th>
              <th>Xem chi tiết</th>
            </tr>
          </thead>
          <tbody>
            ${sensorsData
              .map(
                (sensor) => `
              <tr>
                <td>${sensor.sensorId}</td>
                <td><code style="color: #d49a6a; background: #fff4e7; padding: 0.25rem 0.5rem; border-radius: 4px; font-size: 0.85rem;">${sensor.sensorCode}</code></td>
                <td>${Utils.formatDate(sensor.installDate)}</td>
                <td>${Utils.formatStatus(sensor.status)}</td>
                <td class="td-action">
                  <button class="btn btn-info-circle btnViewDetail" data-id="${sensor.sensorCode}" title="Xem chi tiết">i</button>
                </td>
              </tr>`,
              )
              .join("")}
          </tbody>
        </table>
      </div>`;
  },

  attachSensorViewEvents(domainPanel) {
    domainPanel.querySelectorAll(".btnViewDetail").forEach((btn) => {
      btn.addEventListener("click", () => {
        const sensorId = btn.dataset.id;
        localStorage.setItem("selectedId", sensorId);
        window.location.href = `/sensors`;
      });
    });
  },
};

const CreateLandPlot = {
  openCreateModal(modal, table) {
    const html = this.buildCreateForm();
    modal.open({ title: "Thêm mới Lô Đất", body: html });
    this.attachEvents(modal, table);
  },

  buildCreateForm() {
    return `
      <div class="nav nav-tabs mb-3" role="tablist">
        <button type="button" class="nav-link active tabBtn" data-tab="1">
          <i class="bi bi-hdd-network me-2"></i>Đã có Domain
        </button>
        <button type="button" class="nav-link tabBtn" data-tab="2">
          <i class="bi bi-plus-circle me-2"></i>Chưa có Domain
        </button>
      </div>

      <!-- TAB 1: Đã có Domain -->
      <div id="tab1" class="tabContent">
        <form id="formTab1">
          <div class="row">
            <!-- Thông tin Vùng trồng -->
            <div class="col-12 mb-3">
              <h6 class="border-bottom pb-2 mb-3">
                <i class="bi bi-server me-2"></i>Thông tin Vùng trồng
              </h6>
            </div>
            
            <div class="col-md-4 mb-3">
              <label class="form-label">Mã IoT Domain <span class="text-danger">*</span></label>
              <input type="text" name="codeIotDomain" class="form-control" placeholder="VD: DM20250001" required>
              <small class="text-muted">Nhập Mã Vùng trồng đã tồn tại</small>
            </div>

            <!-- Thông tin Lô đất -->
            <div class="col-12 mb-3 mt-2">
              <h6 class="border-bottom pb-2 mb-3">
                <i class="bi bi-geo-alt me-2"></i>Thông tin Lô đất
              </h6>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">Tên lô đất <span class="text-danger">*</span></label>
              <input type="text" name="name" class="form-control" placeholder="VD: Lô đất A1" required>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">Loại đất <span class="text-danger">*</span></label>
              <input type="text" name="soilType" class="form-control" placeholder="VD: Đất phù sa" required>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">Diện tích (m²) <span class="text-danger">*</span></label>
              <input type="number" name="area" class="form-control" placeholder="VD: 1000" required>
            </div>

            <div class="col-md-6 mb-3">
              <label class="form-label">Vĩ độ (Latitude) <span class="text-danger">*</span></label>
              <input type="number" step="0.000001" min="-90" max="90" name="latitude" 
                     class="form-control" placeholder="VD: 10.762622" required>
            </div>

            <div class="col-md-6 mb-3">
              <label class="form-label">Kinh độ (Longitude) <span class="text-danger">*</span></label>
              <input type="number" step="0.000001" min="-180" max="180" name="longitude" 
                     class="form-control" placeholder="VD: 106.660172" required>
            </div>
          </div>

          <div class="d-flex justify-content-end gap-2 mt-3 pt-3 border-top">
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
              <i class="bi bi-x-circle me-1"></i>Hủy
            </button>
            <button type="submit" class="btn btn-primary">
              <i class="bi bi-check-circle me-1"></i>Lưu
            </button>
          </div>
        </form>
      </div>

      <!-- TAB 2: Chưa có Domain -->
      <div id="tab2" class="tabContent" style="display: none;">
        <form id="formTab2">
          <div class="row">
            <!-- Thông tin Vùng trồng mới -->
            <div class="col-12 mb-3">
              <h6 class="border-bottom pb-2 mb-3">
                <i class="bi bi-server me-2"></i>Tạo Domain mới
              </h6>
            </div>

            <div class="col-md-8 mb-3">
              <label class="form-label">Tên Vùng trồng <span class="text-danger">*</span></label>
              <input type="text" name="domainName" class="form-control" placeholder="VD: Domain Khu A" required>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">Mô tả</label>
              <textarea name="domainDescription" class="form-control" rows="1" 
                        placeholder="Mô tả ngắn gọn"></textarea>
            </div>

            <!-- Thông tin người dùng -->
            <div class="col-12 mb-3 mt-2">
              <h6 class="border-bottom pb-2 mb-3">
                <i class="bi bi-person me-2"></i>Thông tin Người dùng
              </h6>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">Số điện thoại <span class="text-danger">*</span></label>
              <input type="text" id="userPhone" name="userPhone" class="form-control" 
                     placeholder="VD: 0901234567" required>
              <small class="text-muted">
                <i class="bi bi-info-circle me-1"></i>Enter để tìm
              </small>
            </div>

            <div class="col-md-8 mb-3">
              <label class="form-label">Kết quả tìm kiếm</label>
              <div id="userInfo" >
                <span style="font-style: italic; color: #999;">Nhập số điện thoại để tìm người dùng</span>
              </div>
              <input type="hidden" id="userId" name="userId">
            </div>

            <!-- Thông tin Lô đất -->
            <div class="col-12 mb-3 mt-2">
              <h6 class="border-bottom pb-2 mb-3">
                <i class="bi bi-geo-alt me-2"></i>Thông tin Lô đất
              </h6>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">Tên lô đất <span class="text-danger">*</span></label>
              <input type="text" name="name" class="form-control" placeholder="VD: Lô đất A1" required>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">Loại đất <span class="text-danger">*</span></label>
              <input type="text" name="soilType" class="form-control" placeholder="VD: Đất phù sa" required>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">Diện tích (m²) <span class="text-danger">*</span></label>
              <input type="number" name="area" class="form-control" placeholder="VD: 1000" required>
            </div>

            <div class="col-md-6 mb-3">
              <label class="form-label">Vĩ độ (Latitude) <span class="text-danger">*</span></label>
              <input type="number" step="0.000001" min="-90" max="90" name="latitude" 
                     class="form-control" placeholder="VD: 10.762622" required>
            </div>

            <div class="col-md-6 mb-3">
              <label class="form-label">Kinh độ (Longitude) <span class="text-danger">*</span></label>
              <input type="number" step="0.000001" min="-180" max="180" name="longitude" 
                     class="form-control" placeholder="VD: 106.660172" required>
            </div>
          </div>

          <div class="d-flex justify-content-end gap-2 mt-3 pt-3 border-top">
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
              <i class="bi bi-x-circle me-1"></i>Hủy
            </button>
            <button type="submit" class="btn btn-primary">
              <i class="bi bi-check-circle me-1"></i>Lưu
            </button>
          </div>
        </form>
      </div>`;
  },

  attachEvents(modal, table) {
    const tabBtns = document.querySelectorAll(".tabBtn");
    const tabContents = document.querySelectorAll(".tabContent");
    const formTab1 = document.querySelector("#formTab1");
    const formTab2 = document.querySelector("#formTab2");
    const userPhone = document.querySelector("#userPhone");

    let searchTimeout;

    // Tab switching
    tabBtns.forEach((btn) => {
      btn.addEventListener("click", () => {
        const tabNum = btn.dataset.tab;
        tabBtns.forEach((b) => b.classList.remove("active"));
        tabContents.forEach((c) => (c.style.display = "none"));
        btn.classList.add("active");
        document.querySelector(`#tab${tabNum}`).style.display = "block";
      });
    });

    // Search user
    userPhone.addEventListener("input", () => {
      clearTimeout(searchTimeout);
      searchTimeout = setTimeout(() => this.searchUser(), 1000);
    });

    userPhone.addEventListener("keypress", (e) => {
      if (e.key === "Enter") {
        clearTimeout(searchTimeout);
        this.searchUser();
      }
    });

    // Form 1 submit
    formTab1.addEventListener("submit", async (e) => {
      e.preventDefault();
      const data = new FormData(formTab1);
      await this.submitTab1(data, modal, table);
    });

    // Form 2 submit
    formTab2.addEventListener("submit", async (e) => {
      e.preventDefault();
      const data = new FormData(formTab2);
      await this.submitTab2(data, modal, table);
    });
  },

  async searchUser() {
    const phone = document.querySelector("#userPhone").value.trim();
    const userInfo = document.querySelector("#userInfo");
    const userId = document.querySelector("#userId");

    if (!phone) {
      userInfo.innerHTML =
        '<span style="font-style: italic; color: #999;">Nhập số điện thoại để tìm người dùng</span>';
      userId.value = "";
      return;
    }

    try {
      const res = await App.api.get(App.API.DOMAINS.FIND_BY_PHONE(phone));
      const user = res?.data?.data;

      if (user) {
        userInfo.innerHTML = `<i class="bi bi-check-circle-fill me-2" style="color: #198754;"></i><span style="color: #198754;">Người dùng: ${user.hoVaTen} (${user.phoneNumber})</span>`;
        userId.value = user.userId;
      } else {
        userInfo.innerHTML =
          '<span style="font-style: italic; color: #999;">Nhập số điện thoại để tìm người dùng</span>';
        userId.value = "";
        Toast.warning("Không tìm thấy người dùng");
      }
    } catch (err) {
      console.error("Error:", err);
      Toast.error("Lỗi khi tìm kiếm người dùng");
    }
  },

  async submitTab1(data, modal, table) {
    try {
      const url = `${App.API.LANDPLOTS.ROOT()}/${encodeURIComponent(data.get("codeIotDomain"))}`;

      const payload = {
        name: data.get("name"),
        area: parseFloat(data.get("area")),
        soilType: data.get("soilType"),
        latitude: parseFloat(data.get("latitude")),
        longitude: parseFloat(data.get("longitude")),
        domainId: 0,
        userId: 0,
      };

      const res = await App.api.post(url, payload);

      if (!res?.data?.success) {
        Toast.error(res?.data?.message || "Tạo thất bại!");
        return;
      }

      Toast.success("Tạo lô đất thành công!");
      modal.close();
      modal.clearContent();
      table.loadData();
    } catch (err) {
      Toast.error(err?.response?.data?.message || "Có lỗi!");
      console.error(err);
    }
  },

  async submitTab2(data, modal, table) {
    const userId = document.querySelector("#userId").value;

    if (!userId) {
      Toast.warning("Vui lòng chọn người dùng");
      return;
    }

    try {
      const domainRes = await App.api.post(App.API.DOMAINS.ROOT(), {
        name: data.get("domainName"),
        description: data.get("domainDescription"),
        userId: parseInt(userId),
      });

      if (!domainRes?.data?.success) {
        Toast.error("Tạo domain thất bại!");
        return;
      }

      const iotDomain = await App.api.get(App.API.DOMAINS.FIND_NEW_DOMAIN());
      console.log("Domain:", iotDomain);
      const codeIotDomain = iotDomain?.data?.data?.codeIotDomain;

      if (!codeIotDomain) {
        Toast.error("Không tìm thấy domain vừa tạo!");
        return;
      }

      const url = `${App.API.LANDPLOTS.ROOT()}/${encodeURIComponent(codeIotDomain)}`;

      const payload = {
        name: data.get("name"),
        area: parseFloat(data.get("area")),
        soilType: data.get("soilType"),
        latitude: parseFloat(data.get("latitude")),
        longitude: parseFloat(data.get("longitude")),
        domainId: 0,
        userId: 0,
      };

      const res = await App.api.post(url, payload);

      if (!res?.data?.success) {
        Toast.error(res?.data?.message || "Tạo thất bại!");
        return;
      }

      Toast.success("Tạo domain và lô đất thành công!");
      modal.close();
      modal.clearContent();
      table.loadData();
    } catch (err) {
      Toast.error(err?.response?.data?.message || "Có lỗi!");
      console.error(err);
    }
  },
};
// Main Application Logic
document.addEventListener("DOMContentLoaded", () => {
  // Initialize Components
  const detailPanel = new DetailPanel({
    wrapperId: "master-detail-wrapper",
    masterId: "masterPanel",
  });

  const landplotModal = new CustomModal({
    modalId: "customModal",
    contentId: "customModalContent",
    width: "70%",
  });

  const table = new CustomTable({
    ...tableConfig,
    containerId: "landPlotTableContainer",
    pageSize: 10,
    onEdit: async (landplot) =>
      LandPlotDetail.openEditPanel(detailPanel, landplot, table),
    onDelete: async (landplot) => {
      try {
        await App.api.delete(App.API.LANDPLOTS.BY_ID(landplot.landPlotId));
        Toast.success("Xóa thành công!");
        table.loadData();
      } catch (error) {
        Toast.error("Lỗi khi xóa!");
      }
    },
  });

  // Create New LandPlot Button
  const newBtn = document.getElementById("newLandPlotBtn");
  if (newBtn) {
    newBtn.onclick = () => CreateLandPlot.openCreateModal(landplotModal, table);
  }

  // Search Configuration
  const search = new SearchInput({
    containerId: "search-container",
    onChange: (values) => {
      currentFilters = {};
      if (values.keywordSearch?.trim())
        currentFilters.keyword = values.keywordSearch.trim();
      if (values.soilTypeSearch?.trim())
        currentFilters.soilType = values.soilTypeSearch.trim();
      if (values.domainNameSearch?.trim())
        currentFilters.domainName = values.domainNameSearch.trim();
      if (values.codeIotLandplotSearch?.trim())
        currentFilters.codeIotLandplot = values.codeIotLandplotSearch.trim();
      if (values.phoneNumberSearch?.trim())
        currentFilters.phoneNumber = values.phoneNumberSearch.trim();

      console.log("Current filters:", currentFilters);
      table.loadData(1);
    },
    onEnter: () => table.loadData(1),
  });

  search.addTextInput({ id: "keywordSearch", placeholder: "Tên lô đất" });
  search.addTextInput({ id: "soilTypeSearch", placeholder: "Loại đất" });
  search.addTextInput({
    id: "domainNameSearch",
    placeholder: "Tên Vùng trồng",
  });
  search.addTextInput({
    id: "codeIotLandplotSearch",
    placeholder: "Mã lô đất",
  });
  search.addTextInput({
    id: "phoneNumberSearch",
    placeholder: "Số điện thoại",
  });
  search.addResetButton({ className: "ms-2" });

  // Initial Load
  table.loadData();
});
