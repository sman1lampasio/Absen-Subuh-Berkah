package com.example.data.network

object AppsScriptTemplate {
    val CODE_GS: String = """
/**
 * B-INTEG - Google Apps Script Backend + Portal Web Admin
 * Khusus Pegawai Satuan Polisi Pamong Praja Provinsi Sulawesi Tengah
 *
 * Cara Setup:
 * 1. Buka Google Sheets baru -> Ekstensi -> Apps Script
 * 2. Tempel seluruh kode ini ke Code.gs dan Simpan
 * 3. Klik Terapkan (Deploy) -> Deployment baru -> Jenis: Aplikasi Web
 * 4. Eksekusi sebagai: Saya (Me), Yang memiliki akses: Siapa saja (Anyone)
 * 5. Salin URL Web App:
 *    - Masukkan ke aplikasi Android B-INTEG -> Pengaturan
 *    - Buka URL Web App yang sama di browser untuk mengakses Halaman Web Admin!
 */

const SHEET_ABSENSI = 'Absensi';
const SHEET_PEGAWAI = 'Pegawai';
const SHEET_PENGATURAN = 'Pengaturan';
const DRIVE_FOLDER_NAME = 'AbsenKu_Selfies_SatpolPP';
const DEFAULT_OFFICE_NAME = 'Satuan Polisi Pamong Praja Prov. Sulteng';

function getOrCreateSheets() {
  const ss = SpreadsheetApp.getActiveSpreadsheet();

  let absensi = ss.getSheetByName(SHEET_ABSENSI);
  if (!absensi) {
    absensi = ss.insertSheet(SHEET_ABSENSI);
    absensi.appendRow([
      'id', 'tanggal', 'nip', 'nama', 'jabatan', 'divisi',
      'tipe', 'waktu', 'latitude', 'longitude', 'jarak_meter',
      'status_radius', 'status_kehadiran', 'selfie_url', 'catatan', 'created_at'
    ]);
    absensi.setFrozenRows(1);
  }

  let pegawai = ss.getSheetByName(SHEET_PEGAWAI) || ss.getSheetByName('Karyawan');
  if (!pegawai) {
    pegawai = ss.insertSheet(SHEET_PEGAWAI);
    pegawai.appendRow(['nip', 'nama', 'jabatan', 'divisi', 'shift_mulai', 'shift_selesai', 'aktif']);
    pegawai.setFrozenRows(1);
  }

  let pengaturan = ss.getSheetByName(SHEET_PENGATURAN);
  if (!pengaturan) {
    pengaturan = ss.insertSheet(SHEET_PENGATURAN);
    pengaturan.appendRow(['key', 'value']);
    pengaturan.appendRow(['office_name', DEFAULT_OFFICE_NAME]);
    pengaturan.appendRow(['office_lat', '-0.897553']);
    pengaturan.appendRow(['office_lng', '119.878073']);
    pengaturan.appendRow(['radius_meters', '100']);
    pengaturan.appendRow(['work_start', '08:00']);
    pengaturan.appendRow(['work_end', '16:00']);
    pengaturan.appendRow(['late_tolerance_minutes', '15']);
    pengaturan.appendRow(['work_days', 'Senin - Jumat']);
    pengaturan.setFrozenRows(1);
  }

  return { ss, absensi, pegawai, pengaturan };
}

function jsonResponse(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

function isApiSecretRequired() {
  const expected = PropertiesService.getScriptProperties().getProperty('API_SECRET');
  return Boolean(expected && expected.trim() !== '');
}

function validateApiKey(key) {
  const expected = PropertiesService.getScriptProperties().getProperty('API_SECRET');
  if (!expected || expected.trim() === '') return true;
  return String(key || '').trim() === expected.trim();
}

function doGet(e) {
  try {
    const params = (e && e.parameter) ? e.parameter : {};

    if (params.page === 'pegawai' || params.mode === 'app') {
      getOrCreateSheets();
      return HtmlService.createHtmlOutput(buildPegawaiHtml_())
        .setTitle('B-INTEG • Satpol PP Prov. Sulteng')
        .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL)
        .addMetaTag('viewport', 'width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover');
    }

    if (!params.action || params.page === 'admin') {
      getOrCreateSheets();
      return HtmlService.createHtmlOutput(buildAdminHtml_())
        .setTitle('B-INTEG • Portal Admin Satpol PP Sulteng')
        .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL)
        .addMetaTag('viewport', 'width=device-width, initial-scale=1');
    }

    if (!validateApiKey(params.apiKey || '')) {
      return jsonResponse({ ok: false, message: 'API Secret tidak valid.' });
    }

    const action = params.action;
    const { ss, absensi, pegawai, pengaturan } = getOrCreateSheets();

    if (action === 'ping') {
      return jsonResponse({
        ok: true,
        message: 'Terhubung ke Google Sheets',
        spreadsheetName: ss.getName(),
        serverTime: new Date().toISOString()
      });
    }

    if (action === 'dashboard') {
      const targetDate = params.date || Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
      return jsonResponse(buildDashboard(absensi, pegawai, pengaturan, targetDate));
    }

    if (action === 'history') {
      const nip = params.nip || '';
      return jsonResponse(buildEmployeeHistory(absensi, nip));
    }

    if (action === 'config') {
      return jsonResponse({ ok: true, officeConfig: readOfficeConfig(pengaturan) });
    }

    return jsonResponse({ ok: false, message: 'Action GET tidak dikenal: ' + action });
  } catch (err) {
    return jsonResponse({ ok: false, message: err.toString() });
  }
}

function doPost(e) {
  try {
    const raw = (e && e.postData && e.postData.contents) ? e.postData.contents : '{}';
    const body = JSON.parse(raw);

    if (!validateApiKey(body.apiKey || '')) {
      return jsonResponse({ ok: false, message: 'API Secret tidak valid.' });
    }

    const action = body.action || 'checkin';
    const { absensi, pegawai, pengaturan } = getOrCreateSheets();

    if (action === 'checkin' || action === 'checkout') {
      const id = body.id || Utilities.getUuid();
      const tz = Session.getScriptTimeZone();
      const now = new Date();
      const dateStr = body.date || Utilities.formatDate(now, tz, 'yyyy-MM-dd');
      const timeStr = body.time || Utilities.formatDate(now, tz, 'HH:mm:ss');
      const tipe = (action === 'checkout') ? 'PULANG' : 'MASUK';

      const config = readOfficeConfig(pengaturan);
      const geo = checkGeofence_(body.latitude, body.longitude, config);
      if (!geo.ok) {
        return jsonResponse({ ok: false, message: geo.message, distanceMeters: geo.distance, insideRadius: false });
      }

      let selfieUrl = body.selfieUrl || '';
      if (body.selfieBase64 && body.selfieBase64.length > 20) {
        selfieUrl = saveSelfieToDrive(body.selfieBase64, body.nip || 'PEG', dateStr, tipe);
      }

      const radiusStatus = 'DALAM_RADIUS';
      const attendanceStatus = body.attendanceStatus || computeStatus(tipe, timeStr, config.workStart, config.lateToleranceMinutes);

      absensi.appendRow([
        id,
        dateStr,
        body.nip || '-',
        body.nama || 'Pegawai',
        body.jabatan || '-',
        body.divisi || '-',
        tipe,
        timeStr,
        geo.lat,
        geo.lng,
        geo.distance,
        radiusStatus,
        attendanceStatus,
        selfieUrl,
        body.note || '',
        now.toISOString()
      ]);

      ensurePegawaiRegistered(pegawai, body, config);

      return jsonResponse({
        ok: true,
        message: 'Presensi pegawai berhasil dicatat ke Google Sheets',
        record: {
          id: id,
          date: dateStr,
          nip: body.nip || '-',
          nama: body.nama || 'Pegawai',
          jabatan: body.jabatan || '-',
          divisi: body.divisi || '-',
          type: tipe,
          time: timeStr,
          latitude: geo.lat,
          longitude: geo.lng,
          distanceMeters: geo.distance,
          insideRadius: true,
          attendanceStatus: attendanceStatus,
          selfieUrl: selfieUrl,
          note: body.note || '',
          createdAtIso: now.toISOString()
        }
      });
    }

    if (action === 'save_config') {
      saveOfficeConfig(pengaturan, body);
      return jsonResponse({
        ok: true,
        message: 'Pengaturan waktu & lokasi absensi tersimpan di Sheets.',
        officeConfig: readOfficeConfig(pengaturan)
      });
    }

    return jsonResponse({ ok: false, message: 'Action POST tidak dikenal: ' + action });
  } catch (err) {
    return jsonResponse({ ok: false, message: err.toString() });
  }
}

/* ============================================================================
 * SERVER FUNCTIONS UNTUK HALAMAN WEB ADMIN (google.script.run)
 * ========================================================================== */

function webGetInitialData(apiKey) {
  if (!validateApiKey(apiKey)) {
    return { ok: false, requiresAuth: true, message: 'API Secret tidak valid.' };
  }
  const { ss, absensi, pegawai, pengaturan } = getOrCreateSheets();
  const tz = Session.getScriptTimeZone();
  const today = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd');
  const config = readOfficeConfig(pengaturan);
  const report = buildReportRange(absensi, today, today, 'ALL', 'ALL', '');
  const divisions = collectDivisions(absensi, pegawai);

  return {
    ok: true,
    requiresAuth: isApiSecretRequired(),
    spreadsheetName: ss.getName(),
    today: today,
    config: config,
    summary: report.summary,
    records: report.records,
    divisions: divisions
  };
}

function webSaveSettings(payload) {
  if (!validateApiKey(payload && payload.apiKey)) {
    return { ok: false, message: 'API Secret tidak valid.' };
  }
  const { pengaturan } = getOrCreateSheets();
  saveOfficeConfig(pengaturan, payload || {});
  return {
    ok: true,
    message: 'Pengaturan waktu dan lokasi absensi berhasil disimpan ke Google Sheets.',
    config: readOfficeConfig(pengaturan)
  };
}

function webGetReport(params) {
  if (!validateApiKey(params && params.apiKey)) {
    return { ok: false, message: 'API Secret tidak valid.' };
  }
  const { absensi } = getOrCreateSheets();
  const tz = Session.getScriptTimeZone();
  const today = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd');
  const startDate = (params && params.startDate) ? params.startDate : today;
  const endDate = (params && params.endDate) ? params.endDate : startDate;
  const statusFilter = (params && params.statusFilter) ? params.statusFilter : 'ALL';
  const divisionFilter = (params && params.divisionFilter) ? params.divisionFilter : 'ALL';
  const searchQuery = (params && params.searchQuery) ? params.searchQuery : '';

  const report = buildReportRange(absensi, startDate, endDate, statusFilter, divisionFilter, searchQuery);
  return {
    ok: true,
    startDate: startDate,
    endDate: endDate,
    summary: report.summary,
    records: report.records
  };
}

function webGetPegawaiConfig(apiKey) {
  if (!validateApiKey(apiKey)) {
    return { ok: false, requiresAuth: true, message: 'API Secret tidak valid.' };
  }
  const { ss, pengaturan } = getOrCreateSheets();
  return {
    ok: true,
    requiresAuth: isApiSecretRequired(),
    spreadsheetName: ss.getName(),
    officeConfig: readOfficeConfig(pengaturan)
  };
}

function webGetPegawaiHistory(params) {
  if (!validateApiKey(params && params.apiKey)) {
    return { ok: false, message: 'API Secret tidak valid.' };
  }
  const { absensi } = getOrCreateSheets();
  return buildEmployeeHistory(absensi, (params && params.nip) ? params.nip : '');
}

function webSubmitAttendance(body) {
  try {
    if (!validateApiKey(body && body.apiKey)) {
      return { ok: false, message: 'API Secret tidak valid.' };
    }
    const { absensi, pegawai, pengaturan } = getOrCreateSheets();
    const id = body.id || Utilities.getUuid();
    const tz = Session.getScriptTimeZone();
    const now = new Date();
    const dateStr = body.date || Utilities.formatDate(now, tz, 'yyyy-MM-dd');
    const timeStr = body.time || Utilities.formatDate(now, tz, 'HH:mm:ss');
    const tipe = (body.type === 'PULANG') ? 'PULANG' : 'MASUK';

    const config = readOfficeConfig(pengaturan);
    const geo = checkGeofence_(body.latitude, body.longitude, config);
    if (!geo.ok) {
      return { ok: false, message: geo.message, distanceMeters: geo.distance, insideRadius: false };
    }

    let selfieUrl = body.selfieUrl || '';
    if (body.selfieBase64 && body.selfieBase64.length > 20) {
      selfieUrl = saveSelfieToDrive(body.selfieBase64, body.nip || 'PEG', dateStr, tipe);
    }

    const radiusStatus = 'DALAM_RADIUS';
    const attendanceStatus = body.attendanceStatus || computeStatus(tipe, timeStr, config.workStart, config.lateToleranceMinutes);

    absensi.appendRow([
      id, dateStr, body.nip || '-', body.nama || 'Pegawai',
      body.jabatan || '-', body.divisi || '-', tipe, timeStr,
      geo.lat, geo.lng, geo.distance, radiusStatus, attendanceStatus,
      selfieUrl, body.note || '', now.toISOString()
    ]);
    ensurePegawaiRegistered(pegawai, body, config);

    return {
      ok: true,
      message: 'Presensi pegawai berhasil dicatat ke Google Sheets',
      record: {
        id: id, date: dateStr, nip: body.nip || '-', nama: body.nama || 'Pegawai',
        jabatan: body.jabatan || '-', divisi: body.divisi || '-', type: tipe, time: timeStr,
        latitude: geo.lat, longitude: geo.lng,
        distanceMeters: geo.distance, insideRadius: true,
        attendanceStatus: attendanceStatus, selfieUrl: selfieUrl, note: body.note || '',
        createdAtIso: now.toISOString()
      }
    };
  } catch (err) {
    return { ok: false, message: err.toString() };
  }
}

/* ============================================================================
 * HELPERS DATABASE SHEETS & DRIVE
 * ========================================================================== */

function saveSelfieToDrive(base64Data, nip, dateStr, tipe) {
  try {
    const cleanBase64 = base64Data.replace(/^data:image\/\w+;base64,/, '');
    const bytes = Utilities.base64Decode(cleanBase64);
    const fileName = 'selfie_' + nip + '_' + dateStr + '_' + tipe + '_' + Date.now() + '.jpg';
    const blob = Utilities.newBlob(bytes, 'image/jpeg', fileName);

    const folders = DriveApp.getFoldersByName(DRIVE_FOLDER_NAME);
    const folder = folders.hasNext() ? folders.next() : DriveApp.createFolder(DRIVE_FOLDER_NAME);
    const file = folder.createFile(blob);
    file.setSharing(DriveApp.Access.ANYONE_WITH_LINK, DriveApp.Permission.VIEW);
    return 'https://drive.google.com/uc?export=view&id=' + file.getId();
  } catch (err) {
    return '';
  }
}

function ensurePegawaiRegistered(pegawaiSheet, body, config) {
  if (!body.nip) return;
  const rows = pegawaiSheet.getDataRange().getValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0]) === String(body.nip)) return;
  }
  pegawaiSheet.appendRow([
    body.nip,
    body.nama || 'Pegawai',
    body.jabatan || 'Polisi Pamong Praja',
    body.divisi || 'Satpol PP Prov. Sulteng',
    (config && config.workStart) ? config.workStart : '08:00',
    (config && config.workEnd) ? config.workEnd : '16:00',
    'YA'
  ]);
}

function checkGeofence_(lat, lng, cfg) {
  const la = Number(lat), lo = Number(lng);
  if (!isFinite(la) || !isFinite(lo) || (la === 0 && lo === 0)) {
    return { ok: false, lat: 0, lng: 0, distance: 0, message: 'Koordinat GPS tidak valid. Aktifkan GPS lalu coba lagi.' };
  }
  const R = 6371000, r = Math.PI / 180;
  const oLa = Number(cfg.latitude), oLo = Number(cfg.longitude);
  const dL = (oLa - la) * r, dN = (oLo - lo) * r;
  const x = Math.sin(dL / 2) * Math.sin(dL / 2) + Math.cos(la * r) * Math.cos(oLa * r) * Math.sin(dN / 2) * Math.sin(dN / 2);
  const dist = Math.round(R * 2 * Math.atan2(Math.sqrt(x), Math.sqrt(1 - x)) * 10) / 10;
  const maxR = Math.max(10, Number(cfg.radiusMeters || 100));
  if (dist > maxR) {
    return { ok: false, lat: la, lng: lo, distance: dist, message: 'Presensi ditolak! Di luar lokasi dashboard (' + Math.round(dist) + 'm, maks ' + maxR + 'm).' };
  }
  return { ok: true, lat: la, lng: lo, distance: dist, message: '' };
}

function computeStatus(tipe, timeStr, workStart, lateToleranceMinutes) {
  if (tipe === 'PULANG') return 'PULANG';
  const hhmm = (timeStr || '00:00').substring(0, 5);
  const startParts = String(workStart || '08:00').split(':');
  const timeParts = hhmm.split(':');
  const startMins = (Number(startParts[0] || 8) * 60) + Number(startParts[1] || 0) + Number(lateToleranceMinutes || 0);
  const checkMins = (Number(timeParts[0] || 0) * 60) + Number(timeParts[1] || 0);
  return (checkMins <= startMins) ? 'TEPAT_WAKTU' : 'TERLAMBAT';
}

function readOfficeConfig(pengaturanSheet) {
  const rows = pengaturanSheet.getDataRange().getValues();
  const map = {};
  for (let i = 1; i < rows.length; i++) {
    map[String(rows[i][0])] = String(rows[i][1]);
  }
  return {
    officeName: map['office_name'] || DEFAULT_OFFICE_NAME,
    latitude: Number(map['office_lat'] || -0.897553),
    longitude: Number(map['office_lng'] || 119.878073),
    radiusMeters: Number(map['radius_meters'] || 100),
    workStart: map['work_start'] || '08:00',
    workEnd: map['work_end'] || '16:00',
    lateToleranceMinutes: Number(map['late_tolerance_minutes'] || 15),
    workDays: map['work_days'] || 'Senin - Jumat'
  };
}

function saveOfficeConfig(pengaturanSheet, body) {
  const updates = {
    office_name: body.officeName,
    office_lat: body.latitude,
    office_lng: body.longitude,
    radius_meters: body.radiusMeters,
    work_start: body.workStart,
    work_end: body.workEnd,
    late_tolerance_minutes: body.lateToleranceMinutes,
    work_days: body.workDays
  };
  const data = pengaturanSheet.getDataRange().getValues();
  Object.keys(updates).forEach(function (k) {
    if (updates[k] === undefined || updates[k] === null || updates[k] === '') return;
    let found = false;
    for (let i = 1; i < data.length; i++) {
      if (String(data[i][0]) === k) {
        pengaturanSheet.getRange(i + 1, 2).setValue(updates[k]);
        found = true;
        break;
      }
    }
    if (!found) {
      pengaturanSheet.appendRow([k, updates[k]]);
    }
  });
}

function collectDivisions(absensiSheet, pegawaiSheet) {
  const set = {};
  const pRows = pegawaiSheet.getDataRange().getValues();
  for (let i = 1; i < pRows.length; i++) {
    const d = String(pRows[i][3] || '').trim();
    if (d && d !== '-') set[d] = true;
  }
  const aRows = absensiSheet.getDataRange().getValues();
  for (let i = 1; i < aRows.length; i++) {
    const d = String(aRows[i][5] || '').trim();
    if (d && d !== '-') set[d] = true;
  }
  return Object.keys(set).sort();
}

function buildReportRange(absensiSheet, startDate, endDate, statusFilter, divisionFilter, searchQuery) {
  const rows = absensiSheet.getDataRange().getValues();
  const records = [];
  const q = String(searchQuery || '').toLowerCase().trim();
  let checkInCount = 0;
  let onTimeCount = 0;
  let lateCount = 0;
  let checkOutCount = 0;
  let outsideRadiusCount = 0;

  for (let i = 1; i < rows.length; i++) {
    const r = rows[i];
    const rowDate = formatDateCell(r[1]);
    if (!rowDate) continue;
    if (startDate && rowDate < startDate) continue;
    if (endDate && rowDate > endDate) continue;

    const inside = String(r[11]) === 'DALAM_RADIUS';
    const status = String(r[12] || '');
    const divisi = String(r[5] || '');
    const nama = String(r[3] || '');
    const nip = String(r[2] || '');

    if (divisionFilter && divisionFilter !== 'ALL' && divisi !== divisionFilter) continue;
    if (q && nama.toLowerCase().indexOf(q) === -1 && nip.toLowerCase().indexOf(q) === -1) continue;
    if (statusFilter === 'TEPAT_WAKTU' && status !== 'TEPAT_WAKTU') continue;
    if (statusFilter === 'TERLAMBAT' && status !== 'TERLAMBAT') continue;
    if (statusFilter === 'PULANG' && String(r[6]) !== 'PULANG') continue;
    if (statusFilter === 'LUAR_RADIUS' && inside) continue;

    const rec = {
      id: String(r[0]),
      date: rowDate,
      nip: nip,
      nama: nama,
      jabatan: String(r[4] || ''),
      divisi: divisi,
      type: String(r[6] || ''),
      time: formatTimeCell(r[7]),
      latitude: Number(r[8] || 0),
      longitude: Number(r[9] || 0),
      distanceMeters: Number(r[10] || 0),
      insideRadius: inside,
      attendanceStatus: status,
      selfieUrl: String(r[13] || ''),
      note: String(r[14] || ''),
      createdAtIso: String(r[15] || '')
    };
    records.push(rec);

    if (rec.type === 'MASUK') checkInCount++;
    if (rec.type === 'PULANG') checkOutCount++;
    if (rec.attendanceStatus === 'TEPAT_WAKTU') onTimeCount++;
    if (rec.attendanceStatus === 'TERLAMBAT') lateCount++;
    if (!rec.insideRadius) outsideRadiusCount++;
  }

  records.reverse();
  return {
    summary: {
      totalLogs: records.length,
      checkInCount: checkInCount,
      checkOutCount: checkOutCount,
      onTimeCount: onTimeCount,
      lateCount: lateCount,
      outsideRadiusCount: outsideRadiusCount
    },
    records: records
  };
}

function buildDashboard(absensiSheet, pegawaiSheet, pengaturanSheet, targetDate) {
  const absensiRows = absensiSheet.getDataRange().getValues();
  const pegawaiRows = pegawaiSheet.getDataRange().getValues();
  const officeConfig = readOfficeConfig(pengaturanSheet);

  const records = [];
  const pegawaiMap = {};

  for (let i = 1; i < pegawaiRows.length; i++) {
    const r = pegawaiRows[i];
    if (!r[0]) continue;
    pegawaiMap[String(r[0])] = {
      nip: String(r[0]),
      nama: String(r[1] || ''),
      jabatan: String(r[2] || ''),
      divisi: String(r[3] || ''),
      checkInTime: null,
      checkOutTime: null,
      status: 'BELUM_HADIR',
      distanceMeters: 0,
      insideRadius: true,
      selfieUrl: ''
    };
  }

  for (let i = 1; i < absensiRows.length; i++) {
    const r = absensiRows[i];
    const rowDate = formatDateCell(r[1]);
    if (rowDate !== targetDate) continue;

    const inside = String(r[11]) === 'DALAM_RADIUS';
    const rec = {
      id: String(r[0]),
      date: rowDate,
      nip: String(r[2]),
      nama: String(r[3]),
      jabatan: String(r[4]),
      divisi: String(r[5]),
      type: String(r[6]),
      time: formatTimeCell(r[7]),
      latitude: Number(r[8] || 0),
      longitude: Number(r[9] || 0),
      distanceMeters: Number(r[10] || 0),
      insideRadius: inside,
      attendanceStatus: String(r[12]),
      selfieUrl: String(r[13] || ''),
      note: String(r[14] || ''),
      createdAtIso: String(r[15] || '')
    };
    records.push(rec);

    if (!pegawaiMap[rec.nip]) {
      pegawaiMap[rec.nip] = {
        nip: rec.nip,
        nama: rec.nama,
        jabatan: rec.jabatan,
        divisi: rec.divisi,
        checkInTime: null,
        checkOutTime: null,
        status: 'BELUM_HADIR',
        distanceMeters: rec.distanceMeters,
        insideRadius: rec.insideRadius,
        selfieUrl: rec.selfieUrl
      };
    }

    const emp = pegawaiMap[rec.nip];
    if (rec.type === 'MASUK') {
      emp.checkInTime = rec.time;
      emp.status = rec.attendanceStatus;
      emp.distanceMeters = rec.distanceMeters;
      emp.insideRadius = rec.insideRadius;
      if (rec.selfieUrl) emp.selfieUrl = rec.selfieUrl;
    } else if (rec.type === 'PULANG') {
      emp.checkOutTime = rec.time;
    }
  }

  records.reverse();
  const employees = Object.keys(pegawaiMap).map(function (k) { return pegawaiMap[k]; });
  let onTimeCount = 0;
  let lateCount = 0;
  let checkedOutCount = 0;
  let absentCount = 0;
  let outsideRadiusCount = 0;

  employees.forEach(function (emp) {
    if (emp.status === 'TEPAT_WAKTU') onTimeCount++;
    else if (emp.status === 'TERLAMBAT') lateCount++;
    else absentCount++;
    if (emp.checkOutTime) checkedOutCount++;
    if (emp.checkInTime && !emp.insideRadius) outsideRadiusCount++;
  });

  return {
    ok: true,
    date: targetDate,
    summary: {
      totalEmployees: employees.length,
      presentCount: onTimeCount + lateCount,
      onTimeCount: onTimeCount,
      lateCount: lateCount,
      checkedOutCount: checkedOutCount,
      absentCount: absentCount,
      outsideRadiusCount: outsideRadiusCount
    },
    records: records,
    employees: employees,
    officeConfig: officeConfig
  };
}

function buildEmployeeHistory(absensiSheet, nip) {
  const rows = absensiSheet.getDataRange().getValues();
  const records = [];
  for (let i = 1; i < rows.length; i++) {
    const r = rows[i];
    if (nip && String(r[2]) !== String(nip)) continue;
    records.push({
      id: String(r[0]),
      date: formatDateCell(r[1]),
      nip: String(r[2]),
      nama: String(r[3]),
      jabatan: String(r[4]),
      divisi: String(r[5]),
      type: String(r[6]),
      time: formatTimeCell(r[7]),
      latitude: Number(r[8] || 0),
      longitude: Number(r[9] || 0),
      distanceMeters: Number(r[10] || 0),
      insideRadius: String(r[11]) === 'DALAM_RADIUS',
      attendanceStatus: String(r[12]),
      selfieUrl: String(r[13] || ''),
      note: String(r[14] || ''),
      createdAtIso: String(r[15] || '')
    });
  }
  records.reverse();
  return { ok: true, records: records };
}

function formatDateCell(val) {
  if (val instanceof Date) {
    return Utilities.formatDate(val, Session.getScriptTimeZone(), 'yyyy-MM-dd');
  }
  return String(val || '');
}

function formatTimeCell(val) {
  if (val instanceof Date) {
    return Utilities.formatDate(val, Session.getScriptTimeZone(), 'HH:mm:ss');
  }
  return String(val || '');
}

/* ============================================================================
 * HALAMAN WEB ADMIN (HTML/CSS/JS TERINTEGRASI)
 * ========================================================================== */

function buildAdminHtml_() {
  const needsAuth = isApiSecretRequired();
  return [
    '<!DOCTYPE html><html lang="id"><head><meta charset="utf-8">',
    '<meta name="viewport" content="width=device-width, initial-scale=1">',
    '<title>B-INTEG • Portal Admin Satpol PP Prov. Sulteng</title>',
    '<link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@500;700&family=Plus+Jakarta+Sans:wght@400;600;700;800&display=swap" rel="stylesheet">',
    '<style>',
    ':root{--navy:#0E3C75;--navy-dark:#072347;--gold:#F2C94C;--emerald:#10B981;--amber:#F59E0B;--red:#EF4444;--bg:#F3F6FA;--card:#FFFFFF;--text:#0F172A;--muted:#64748B;--border:#E2E8F0;}',
    '*{box-sizing:border-box;margin:0;padding:0}body{font-family:"Plus Jakarta Sans",sans-serif;background:var(--bg);color:var(--text);line-height:1.5}',
    '.mono{font-family:"JetBrains Mono",monospace}',
    '.topbar{background:linear-gradient(135deg,#164F96 0%,var(--navy) 55%,var(--navy-dark) 100%);color:#fff;padding:18px 24px}',
    '.topbar-inner{max-width:1180px;margin:0 auto;display:flex;flex-wrap:wrap;gap:14px;align-items:center;justify-content:space-between}',
    '.brand{display:flex;align-items:center;gap:12px}.brand-badge{width:42px;height:42px;border-radius:12px;background:rgba(255,255,255,.14);border:1px solid rgba(255,255,255,.25);display:flex;align-items:center;justify-content:center;font-weight:800;font-size:20px;color:var(--gold)}',
    '.brand h1{font-size:17px;font-weight:800}.brand p{font-size:12px;color:rgba(255,255,255,.78)}',
    '.live-pill{display:inline-flex;align-items:center;gap:8px;background:rgba(255,255,255,.12);padding:7px 14px;border-radius:99px;font-size:12px;font-weight:600}.dot{width:8px;height:8px;border-radius:50%;background:var(--emerald)}',
    '.container{max-width:1180px;margin:20px auto;padding:0 16px 40px}',
    '.tabs{display:flex;flex-wrap:wrap;gap:8px;margin-bottom:18px}',
    '.tab-btn{border:1px solid var(--border);background:var(--card);color:var(--muted);padding:10px 18px;border-radius:12px;font-weight:700;font-size:13px;cursor:pointer}',
    '.tab-btn.active{background:var(--navy);color:#fff;border-color:var(--navy)}',
    '.panel{display:none}.panel.active{display:block}',
    '.card{background:var(--card);border:1px solid var(--border);border-radius:18px;padding:20px;margin-bottom:16px}',
    '.card-title{font-size:16px;font-weight:800;color:var(--navy);margin-bottom:14px;display:flex;align-items:center;justify-content:space-between;gap:10px}',
    '.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(210px,1fr));gap:12px}',
    '.kpi-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(175px,1fr));gap:12px;margin-bottom:16px}',
    '.kpi{background:var(--card);border:1px solid var(--border);border-radius:16px;padding:14px 16px}.kpi-label{font-size:12px;color:var(--muted);font-weight:600}.kpi-val{font-size:24px;font-weight:800;margin-top:4px;color:var(--navy)}',
    'label.field{display:block;font-size:12px;font-weight:700;color:var(--muted);margin-bottom:6px}',
    'input,select{width:100%;padding:10px 12px;border:1px solid var(--border);border-radius:10px;font-family:inherit;font-size:13px;background:#fff}',
    '.btn-row{display:flex;flex-wrap:wrap;gap:10px;margin-top:14px}',
    '.btn{border:none;border-radius:10px;padding:10px 16px;font-family:inherit;font-size:13px;font-weight:700;cursor:pointer;display:inline-flex;align-items:center;gap:8px}',
    '.btn-primary{background:var(--navy);color:#fff}.btn-emerald{background:var(--emerald);color:#fff}.btn-outline{background:#fff;color:var(--navy);border:1px solid var(--border)}',
    '.toast{padding:12px 16px;border-radius:12px;font-size:13px;font-weight:600;margin-bottom:14px;display:none}',
    '.toast.ok{display:block;background:#D1FAE5;color:#065F46;border:1px solid #A7F3D0}.toast.err{display:block;background:#FEE2E2;color:#991B1B;border:1px solid #FECACA}',
    '.table-wrap{overflow-x:auto}table{width:100%;border-collapse:collapse;font-size:12.5px}th,td{padding:10px;border-bottom:1px solid var(--border);text-align:left;vertical-align:middle}',
    'th{background:#F8FAFC;color:var(--muted);font-weight:700;font-size:11.5px;text-transform:uppercase}',
    '.badge{display:inline-block;padding:3px 9px;border-radius:99px;font-size:11px;font-weight:700}',
    '.b-ok{background:#D1FAE5;color:#065F46}.b-late{background:#FEF3C7;color:#92400E}.b-out{background:#FEE2E2;color:#991B1B}.b-navy{background:#DBEAFE;color:#1E40AF}',
    '.selfie-thumb{width:38px;height:38px;border-radius:8px;object-fit:cover;border:1px solid var(--border)}',
    '.print-header,.print-footer{display:none}',
    '.auth-overlay{position:fixed;inset:0;background:rgba(7,35,71,.78);display:none;align-items:center;justify-content:center;padding:16px;z-index:50}.auth-box{background:#fff;border-radius:20px;padding:24px;max-width:380px;width:100%}',
    '@media print{body{background:#fff;color:#000}.topbar,.tabs,.no-print,.auth-overlay{display:none!important}.container{max-width:100%;margin:0;padding:0}.panel{display:none!important}#tab-laporan{display:block!important}.card{border:none;padding:0}.print-header{display:block;border-bottom:2px solid #0E3C75;padding-bottom:10px;margin-bottom:14px;text-align:center}.print-footer{display:flex;justify-content:space-between;margin-top:28px;font-size:12px}th{background:#EFEFEF!important;color:#000!important}.selfie-col{display:none!important}}',
    '</style></head><body>',
    '<div class="topbar"><div class="topbar-inner"><div class="brand"><div class="brand-badge">S</div><div><h1>SATPOL PP PROV. SULAWESI TENGAH</h1><p id="ssName">B-INTEG • #BERANI BERINTEGRITAS</p></div></div><div style="display:flex;flex-wrap:wrap;gap:8px;align-items:center"><a href="?page=pegawai" target="_top" style="text-decoration:none;background:rgba(242,201,76,.95);color:#072347;padding:7px 14px;border-radius:99px;font-size:12px;font-weight:800">Mode Presensi Pegawai</a><div class="live-pill"><span class="dot"></span><span id="officeBadge">Google Sheets Aktif</span></div></div></div></div>',
    '<div class="container"><div id="toast" class="toast"></div>',
    '<div class="tabs no-print">',
    '<button class="tab-btn active" onclick="switchTab(\'laporan\', this)">Laporan &amp; Cetak</button>',
    '<button class="tab-btn" onclick="switchTab(\'waktu\', this)">Atur Waktu Absensi</button>',
    '<button class="tab-btn" onclick="switchTab(\'lokasi\', this)">Atur Lokasi Geofence</button></div>',
    '<div id="tab-laporan" class="panel active">',
    '<div class="print-header"><p style="font-size:12px;font-weight:700;letter-spacing:.5px;">PEMERINTAH PROVINSI SULAWESI TENGAH</p><h2 id="printTitle" style="font-size:17px;color:#0E3C75;margin-top:2px;">SATUAN POLISI PAMONG PRAJA • LAPORAN KEHADIRAN PEGAWAI</h2><p id="printMeta" style="font-size:11.5px;color:#334155;margin-top:4px;"></p></div>',
    '<div class="card no-print"><div class="card-title"><span>Filter Laporan Kehadiran Pegawai</span><button class="btn btn-outline" onclick="loadReport()">Muat Ulang</button></div>',
    '<div class="grid"><div><label class="field">Dari Tanggal</label><input type="date" id="fStart"></div><div><label class="field">Sampai Tanggal</label><input type="date" id="fEnd"></div><div><label class="field">Bidang / Unit</label><select id="fDiv"><option value="ALL">Semua Unit</option></select></div><div><label class="field">Status</label><select id="fStatus"><option value="ALL">Semua Status</option><option value="TEPAT_WAKTU">Tepat Waktu</option><option value="TERLAMBAT">Terlambat</option><option value="PULANG">Check-Out Pulang</option><option value="LUAR_RADIUS">Di Luar Radius GPS</option></select></div><div><label class="field">Cari Nama / NIP Pegawai</label><input type="text" id="fSearch" placeholder="Ketik nama atau NIP..."></div></div>',
    '<div class="btn-row"><button class="btn btn-primary" onclick="loadReport()">Tampilkan Laporan</button><button class="btn btn-emerald" onclick="printReport()">Cetak Laporan (Print / PDF)</button><button class="btn btn-outline" onclick="exportCsv()">Ekspor CSV</button></div></div>',
    '<div class="kpi-grid"><div class="kpi"><div class="kpi-label">Total Catatan</div><div class="kpi-val" id="kTotal">0</div></div><div class="kpi"><div class="kpi-label">Tepat Waktu</div><div class="kpi-val" style="color:var(--emerald)" id="kOnTime">0</div></div><div class="kpi"><div class="kpi-label">Terlambat</div><div class="kpi-val" style="color:var(--amber)" id="kLate">0</div></div><div class="kpi"><div class="kpi-label">Luar Radius GPS</div><div class="kpi-val" style="color:var(--red)" id="kOut">0</div></div></div>',
    '<div class="card"><div class="card-title no-print"><span>Data Kehadiran Pegawai</span><span class="mono" style="font-size:12px;color:var(--muted)" id="reportCountLabel">0 baris</span></div>',
    '<div class="table-wrap"><table><thead><tr><th>Tanggal</th><th>NIP</th><th>Nama Pegawai &amp; Unit</th><th>Tipe</th><th>Waktu</th><th>Lokasi GPS &amp; Jarak</th><th>Status</th><th class="selfie-col">Selfie</th><th>Catatan</th></tr></thead><tbody id="reportBody"><tr><td colspan="9" style="text-align:center;padding:24px;color:var(--muted)">Memuat data...</td></tr></tbody></table></div></div>',
    '<div class="print-footer"><div>Dicetak melalui Portal Web Admin Satpol PP Prov. Sulteng</div><div style="text-align:center">Mengetahui,<br>Kasubbag Kepegawaian / Admin<br><br><br>( ____________________ )</div></div></div>',
    '<div id="tab-waktu" class="panel"><div class="card"><div class="card-title"><span>Pengaturan Jam Kerja &amp; Toleransi Keterlambatan</span></div>',
    '<div class="grid"><div><label class="field">Jam Masuk Kerja</label><input type="time" id="cfgWorkStart" value="08:00"></div><div><label class="field">Jam Pulang Kerja</label><input type="time" id="cfgWorkEnd" value="16:00"></div><div><label class="field">Toleransi Terlambat (Menit)</label><input type="number" id="cfgTolerance" min="0" max="120" value="15"></div><div><label class="field">Hari Kerja Aktif</label><select id="cfgWorkDays"><option value="Senin - Jumat">Senin - Jumat (5 Hari)</option><option value="Senin - Sabtu">Senin - Sabtu (6 Hari)</option><option value="Shift Harian">Setiap Hari (Shift)</option></select></div></div>',
    '<div class="btn-row"><button class="btn btn-primary" onclick="saveSettings()">Simpan Pengaturan Waktu ke Sheets</button></div></div></div>',
    '<div id="tab-lokasi" class="panel"><div class="card"><div class="card-title"><span>Pengaturan Titik Geofence &amp; Radius Kantor</span></div>',
    '<div class="grid"><div><label class="field">Nama Lokasi / Kantor</label><input type="text" id="cfgOfficeName" placeholder="Satuan Polisi Pamong Praja Prov. Sulteng"></div><div><label class="field">Radius Toleransi (Meter)</label><input type="number" id="cfgRadius" min="20" max="5000" value="100"></div><div><label class="field">Latitude</label><input type="number" step="0.000001" id="cfgLat"></div><div><label class="field">Longitude</label><input type="number" step="0.000001" id="cfgLng"></div></div>',
    '<div class="btn-row"><button class="btn btn-outline" onclick="useBrowserGps()">Gunakan Lokasi GPS Browser Saat Ini</button><button class="btn btn-outline" onclick="openGoogleMapsPreview()">Buka Titik di Google Maps</button><button class="btn btn-emerald" onclick="saveSettings()">Simpan Lokasi ke Google Sheets</button></div></div></div></div>',
    '<div id="authModal" class="auth-overlay"><div class="auth-box"><h3 style="color:var(--navy);margin-bottom:6px">Verifikasi API Secret</h3><p style="font-size:12.5px;color:var(--muted);margin-bottom:14px">Apps Script ini dilindungi API_SECRET.</p><input type="password" id="authKeyInput" placeholder="API Secret"><div class="btn-row"><button class="btn btn-primary" style="width:100%;justify-content:center" onclick="submitAuth()">Masuk Portal Admin</button></div></div></div>',
    '<script>',
    'var NEUTRAL_RECORDS = [], API_KEY = "", NEEDS_AUTH = ' + (needsAuth ? 'true' : 'false') + ';',
    'window.addEventListener("DOMContentLoaded", function(){ if (NEEDS_AUTH) document.getElementById("authModal").style.display = "flex"; else initPortal(); });',
    'function submitAuth(){ API_KEY = document.getElementById("authKeyInput").value.trim(); document.getElementById("authModal").style.display = "none"; initPortal(); }',
    'function initPortal(){ google.script.run.withSuccessHandler(function(res){ if (!res || !res.ok) { showToast((res && res.message) || "Gagal memuat data.", false); if (res && res.requiresAuth) document.getElementById("authModal").style.display = "flex"; return; } document.getElementById("ssName").textContent = "Database: " + res.spreadsheetName; document.getElementById("fStart").value = res.today; document.getElementById("fEnd").value = res.today; applyConfigToUi(res.config); populateDivisions(res.divisions || []); renderReport(res.summary, res.records); }).withFailureHandler(function(err){ showToast("Error: " + err.message, false); }).webGetInitialData(API_KEY); }',
    'function applyConfigToUi(cfg){ if (!cfg) return; document.getElementById("officeBadge").textContent = cfg.officeName + " (" + cfg.workStart + "-" + cfg.workEnd + ")"; document.getElementById("cfgWorkStart").value = cfg.workStart || "08:00"; document.getElementById("cfgWorkEnd").value = cfg.workEnd || "16:00"; document.getElementById("cfgTolerance").value = cfg.lateToleranceMinutes != null ? cfg.lateToleranceMinutes : 15; document.getElementById("cfgWorkDays").value = cfg.workDays || "Senin - Jumat"; document.getElementById("cfgOfficeName").value = cfg.officeName || "Satuan Polisi Pamong Praja Prov. Sulteng"; document.getElementById("cfgRadius").value = cfg.radiusMeters || 100; document.getElementById("cfgLat").value = cfg.latitude || -0.897553; document.getElementById("cfgLng").value = cfg.longitude || 119.878073; }',
    'function populateDivisions(divs){ var sel = document.getElementById("fDiv"); sel.innerHTML = "<option value=\\"ALL\\">Semua Unit</option>"; divs.forEach(function(d){ var opt = document.createElement("option"); opt.value = d; opt.textContent = d; sel.appendChild(opt); }); }',
    'function switchTab(id, btn){ document.querySelectorAll(".panel").forEach(function(p){ p.classList.remove("active"); }); document.querySelectorAll(".tab-btn").forEach(function(b){ b.classList.remove("active"); }); document.getElementById("tab-" + id).classList.add("active"); if (btn) btn.classList.add("active"); }',
    'function loadReport(){ var params = { apiKey: API_KEY, startDate: document.getElementById("fStart").value, endDate: document.getElementById("fEnd").value, divisionFilter: document.getElementById("fDiv").value, statusFilter: document.getElementById("fStatus").value, searchQuery: document.getElementById("fSearch").value }; google.script.run.withSuccessHandler(function(res){ if (!res || !res.ok) { showToast((res && res.message) || "Gagal memuat laporan", false); return; } renderReport(res.summary, res.records); }).withFailureHandler(function(err){ showToast("Error: " + err.message, false); }).webGetReport(params); }',
    'function renderReport(sum, recs){ NEUTRAL_RECORDS = recs || []; var s = sum || {totalLogs:0,onTimeCount:0,lateCount:0,outsideRadiusCount:0}; document.getElementById("kTotal").textContent = s.totalLogs; document.getElementById("kOnTime").textContent = s.onTimeCount; document.getElementById("kLate").textContent = s.lateCount; document.getElementById("kOut").textContent = s.outsideRadiusCount; document.getElementById("reportCountLabel").textContent = NEUTRAL_RECORDS.length + " baris"; var tbody = document.getElementById("reportBody"); if (!NEUTRAL_RECORDS.length) { tbody.innerHTML = "<tr><td colspan=\\"9\\" style=\\"text-align:center;padding:24px;color:var(--muted)\\">Tidak ada data presensi pegawai pada rentang filter ini.</td></tr>"; return; } var html = ""; NEUTRAL_RECORDS.forEach(function(r){ var stClass = r.attendanceStatus === "TEPAT_WAKTU" ? "b-ok" : (r.attendanceStatus === "TERLAMBAT" ? "b-late" : "b-navy"); var radClass = r.insideRadius ? "b-ok" : "b-out"; var radText = Math.round(r.distanceMeters) + "m (" + (r.insideRadius ? "Dalam" : "Luar") + ")"; var selfieHtml = r.selfieUrl ? "<a href=\\"" + esc(r.selfieUrl) + "\\" target=\\"_blank\\"><img class=\\"selfie-thumb\\" src=\\"" + esc(r.selfieUrl) + "\\" alt=\\"Selfie\\"></a>" : "-"; html += "<tr><td class=\\"mono\\">" + esc(r.date) + "</td><td class=\\"mono\\">" + esc(r.nip) + "</td><td><b>" + esc(r.nama) + "</b><br><span style=\\"color:var(--muted);font-size:11px\\">" + esc(r.jabatan) + " • " + esc(r.divisi) + "</span></td><td><span class=\\"badge b-navy\\">" + esc(r.type) + "</span></td><td class=\\"mono\\"><b>" + esc(r.time) + "</b></td><td><span class=\\"badge " + radClass + "\\">" + radText + "</span><div class=\\"mono\\" style=\\"font-size:10.5px;color:var(--muted);margin-top:2px\\">" + Number(r.latitude).toFixed(5) + ", " + Number(r.longitude).toFixed(5) + "</div></td><td><span class=\\"badge " + stClass + "\\">" + esc(r.attendanceStatus.replace("_", " ")) + "</span></td><td class=\\"selfie-col\\">" + selfieHtml + "</td><td>" + esc(r.note || "-") + "</td></tr>"; }); tbody.innerHTML = html; }',
    'function saveSettings(){ var payload = { apiKey: API_KEY, workStart: document.getElementById("cfgWorkStart").value, workEnd: document.getElementById("cfgWorkEnd").value, lateToleranceMinutes: Number(document.getElementById("cfgTolerance").value || 15), workDays: document.getElementById("cfgWorkDays").value, officeName: document.getElementById("cfgOfficeName").value.trim() || "Satuan Polisi Pamong Praja Prov. Sulteng", radiusMeters: Number(document.getElementById("cfgRadius").value || 100), latitude: Number(document.getElementById("cfgLat").value || 0), longitude: Number(document.getElementById("cfgLng").value || 0) }; google.script.run.withSuccessHandler(function(res){ if (res && res.ok) { applyConfigToUi(res.config); showToast(res.message, true); } else { showToast((res && res.message) || "Gagal menyimpan.", false); } }).withFailureHandler(function(err){ showToast("Error: " + err.message, false); }).webSaveSettings(payload); }',
    'function useBrowserGps(){ if (!navigator.geolocation) { showToast("Browser tidak mendukung Geolocation.", false); return; } navigator.geolocation.getCurrentPosition(function(pos){ document.getElementById("cfgLat").value = pos.coords.latitude.toFixed(6); document.getElementById("cfgLng").value = pos.coords.longitude.toFixed(6); showToast("Koordinat GPS browser diisi. Klik Simpan Lokasi untuk menerapkan.", true); }, function(err){ showToast("Gagal mengambil GPS: " + err.message, false); }, {enableHighAccuracy:true}); }',
    'function openGoogleMapsPreview(){ var lat = document.getElementById("cfgLat").value, lng = document.getElementById("cfgLng").value; window.open("https://maps.google.com/?q=" + lat + "," + lng, "_blank"); }',
    'function printReport(){ var sDate = document.getElementById("fStart").value, eDate = document.getElementById("fEnd").value, office = document.getElementById("cfgOfficeName").value || "Satuan Polisi Pamong Praja Prov. Sulteng"; document.getElementById("printTitle").textContent = "LAPORAN KEHADIRAN PEGAWAI • " + office.toUpperCase(); document.getElementById("printMeta").textContent = "Periode: " + sDate + " s/d " + eDate + " | Dicetak: " + new Date().toLocaleString("id-ID"); window.print(); }',
    'function exportCsv(){ if (!NEUTRAL_RECORDS.length) { showToast("Tidak ada data untuk diekspor.", false); return; } var header = ["Tanggal","NIP","Nama_Pegawai","Jabatan","Unit","Tipe","Waktu","Latitude","Longitude","Jarak_Meter","Status_Radius","Status_Kehadiran","Selfie_URL","Catatan"]; var rows = [header.join(",")]; NEUTRAL_RECORDS.forEach(function(r){ var line = [r.date,r.nip,r.nama,r.jabatan,r.divisi,r.type,r.time,r.latitude,r.longitude,r.distanceMeters,r.insideRadius?"DALAM_RADIUS":"LUAR_RADIUS",r.attendanceStatus,r.selfieUrl,r.note].map(function(v){ return "\\"" + String(v || "").replace(/"/g,"\\"\\"") + "\\""; }); rows.push(line.join(",")); }); var blob = new Blob([rows.join("\\n")], {type:"text/csv;charset=utf-8;"}); var a = document.createElement("a"); a.href = URL.createObjectURL(blob); a.download = "laporan_presensi_satpolpp_" + document.getElementById("fStart").value + ".csv"; a.click(); }',
    'function showToast(msg, ok){ var el = document.getElementById("toast"); el.textContent = msg; el.className = "toast " + (ok ? "ok" : "err"); setTimeout(function(){ el.style.display = "none"; }, 5000); el.style.display = "block"; }',
    'function esc(s){ return String(s || "").replace(/&/g,"&amp;").replace(/</g,"&lt;").replace(/>/g,"&gt;").replace(/"/g,"&quot;"); }',
    '</script></body></html>'
  ].join('\n');
}

/* ============================================================================
 * HALAMAN WEB PRESENSI PEGAWAI (MOBILE-FIRST / IPHONE READY)
 * Akses melalui URL Web App + ?page=pegawai
 * ========================================================================== */

function buildPegawaiHtml_() {
  const needsAuth = isApiSecretRequired();
  return [
    '<!DOCTYPE html><html lang="id"><head><meta charset="utf-8">',
    '<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover">',
    '<meta name="theme-color" content="#0E3C75">',
    '<meta name="apple-mobile-web-app-capable" content="yes">',
    '<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">',
    '<meta name="apple-mobile-web-app-title" content="B-INTEG">',
    '<title>B-INTEG • Satpol PP Prov. Sulteng</title>',
    '<link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@500;700&family=Plus+Jakarta+Sans:wght@400;600;700;800&display=swap" rel="stylesheet">',
    '<style>',
    ':root{--navy:#0E3C75;--navy-mid:#164F96;--navy-deep:#072347;--gold:#F2C94C;--emerald:#10B981;--amber:#F59E0B;--bg:#F3F6FA;--card:#fff;--text:#0F172A;--muted:#64748B;--border:#E2E8F0;--sb:env(safe-area-inset-bottom,0px);--st:env(safe-area-inset-top,0px)}',
    '*{box-sizing:border-box;margin:0;padding:0;-webkit-tap-highlight-color:transparent}',
    'body{font-family:"Plus Jakarta Sans",-apple-system,sans-serif;background:var(--bg);color:var(--text);padding-top:var(--st);padding-bottom:calc(74px + var(--sb))}',
    '.mono{font-family:"JetBrains Mono",monospace}.wrap{max-width:540px;margin:0 auto;padding:14px 16px}',
    '.view{display:none;flex-direction:column;gap:12px}.view.active{display:flex}',
    '.topbar{display:flex;align-items:center;gap:12px}.badge-logo{width:42px;height:42px;border-radius:12px;background:var(--navy);border:1.5px solid var(--gold);color:var(--gold);display:flex;align-items:center;justify-content:center;font-weight:800;font-size:18px}',
    '.card{background:var(--card);border:1px solid var(--border);border-radius:18px;padding:14px}',
    '.hero{border-radius:22px;padding:18px;color:#fff;background:linear-gradient(180deg,var(--navy-mid),var(--navy) 55%,var(--navy-deep));display:flex;flex-direction:column;gap:12px;box-shadow:0 8px 22px rgba(7,35,71,.2)}',
    '.geo-box{background:rgba(255,255,255,.12);border:1px solid rgba(255,255,255,.2);border-radius:14px;padding:11px;cursor:pointer}',
    '.ring{width:136px;height:136px;margin:4px auto;border-radius:50%;border:8px solid rgba(255,255,255,.18);display:flex;flex-direction:column;align-items:center;justify-content:center;text-align:center}',
    '.slots{display:grid;grid-template-columns:repeat(3,1fr);gap:6px;background:rgba(255,255,255,.1);padding:10px 8px;border-radius:14px;text-align:center;font-size:11px}',
    '.btn{width:100%;min-height:48px;border:none;border-radius:14px;font-family:inherit;font-weight:700;font-size:14px;cursor:pointer;display:flex;align-items:center;justify-content:center;gap:8px}',
    '.btn-navy{background:var(--navy);color:#fff}.btn-emerald{background:var(--emerald);color:#fff}.btn-gold{background:var(--gold);color:var(--navy-deep)}.btn-outline{background:#fff;color:var(--navy);border:1px solid var(--border)}',
    '.field{margin-bottom:10px}.field label{display:block;font-size:11.5px;font-weight:700;color:var(--muted);margin-bottom:4px}.field input{width:100%;min-height:44px;border:1px solid #CBD5E1;border-radius:12px;padding:10px 12px;font-size:14px;font-family:inherit}',
    '.nav{position:fixed;left:0;right:0;bottom:0;background:#fff;border-top:1px solid var(--border);padding:6px 8px calc(6px + var(--sb));z-index:20}.nav-in{max-width:540px;margin:0 auto;display:grid;grid-template-columns:repeat(3,1fr);gap:4px}',
    '.nav button{border:none;background:transparent;color:var(--muted);font-family:inherit;font-size:11.5px;font-weight:700;padding:8px 4px;border-radius:12px;cursor:pointer}.nav button.active{background:#D9E6F7;color:var(--navy)}',
    '.pill{padding:3px 8px;border-radius:99px;font-size:10.5px;font-weight:800}.ok{background:#D1FAE5;color:#065F46}.warn{background:#FEF3C7;color:#92400E}.nv{background:#DBEAFE;color:#1E40AF}',
    '.toast{position:fixed;left:50%;bottom:calc(80px + var(--sb));transform:translateX(-50%);background:#0F172A;color:#fff;padding:10px 16px;border-radius:12px;font-size:12.5px;font-weight:600;display:none;z-index:90;max-width:92%}',
    '.modal{position:fixed;inset:0;background:rgba(7,35,71,.94);color:#fff;z-index:60;display:none;flex-direction:column;padding:16px;gap:12px}.modal.show{display:flex}',
    '.preview{flex:1;border-radius:20px;overflow:hidden;background:#0A1526;border:2px solid var(--gold);display:flex;align-items:center;justify-content:center}.preview img{width:100%;height:100%;object-fit:cover}',
    '</style></head><body><div class="wrap">',
    '<section id="v-beranda" class="view active">',
    '<div class="topbar"><div class="badge-logo">S</div><div style="flex:1"><div style="font-size:10.5px;font-weight:700;color:var(--muted)">SATPOL PP SULTENG • #BERANI</div><div style="font-size:17px;font-weight:800">B-INTEG</div><div style="font-size:10px;font-weight:800;color:var(--navy);letter-spacing:.6px">BERINTEGRITAS</div></div><span class="pill ok">Sheets Aktif</span></div>',
    '<div class="card" style="display:flex;align-items:center;gap:12px"><div id="pAv" style="width:48px;height:48px;border-radius:12px;background:#D9E6F7;color:var(--navy);display:flex;align-items:center;justify-content:center;font-weight:800">PE</div><div style="flex:1;min-width:0"><div id="pNm" style="font-weight:800;font-size:15px">Pegawai Satpol PP</div><div id="pNp" class="mono" style="font-size:11.5px;color:var(--muted)">NIP. 198501012010011001</div><div id="pDv" style="font-size:11px;color:var(--muted)">Satpol PP Prov. Sulteng</div></div></div>',
    '<div class="hero">',
    '<div style="display:flex;justify-content:space-between;align-items:center"><span style="font-size:11px;font-weight:800;background:rgba(255,255,255,.16);padding:5px 10px;border-radius:99px">NORMAL</span><span id="clk" class="mono" style="font-weight:700;font-size:14px">--:--:-- WITA</span></div>',
    '<div><div id="shf" style="font-weight:800;font-size:16px">08:00 - 16:00</div><div style="font-size:10.5px;font-weight:800;color:var(--gold);letter-spacing:.7px">#BERANI • BERINTEGRITAS</div></div>',
    '<div class="geo-box" onclick="scanGps()"><div id="ofc" style="font-weight:800;font-size:12.5px">SATUAN POLISI PAMONG PRAJA PROV. SULTENG</div><div id="radInfo" style="font-size:11px;opacity:.8">Radius 100m • Ketuk untuk segarkan GPS</div><div id="gpsTxt" style="font-size:11.5px;font-weight:700;color:var(--gold);margin-top:3px">Memindai lokasi GPS...</div></div>',
    '<div class="ring"><span style="font-size:10px;color:var(--gold);font-weight:800;letter-spacing:.8px">KEHADIRAN</span><b id="pct" style="font-size:30px">0%</b><span style="font-size:10px;opacity:.85">HARI KERJA</span></div>',
    '<div class="slots"><div><div style="opacity:.8">Masuk</div><b id="tIn" class="mono" style="font-size:14px">--:--</b></div><div><div style="opacity:.8">Pulang</div><b id="tOut" class="mono" style="font-size:14px">--:--</b></div><div><div style="opacity:.8">Jarak GPS</div><b id="tDst" class="mono" style="font-size:14px">--</b></div></div>',
    '</div>',
    '<button id="ctaBtn" class="btn btn-navy" onclick="openModal()">Check-In Masuk (Selfie &amp; GPS)</button>',
    '<div class="card" style="font-size:12px;color:var(--muted);line-height:1.45"><b style="color:var(--navy)">Pintasan iPhone:</b> Di Safari ketuk ikon <b>Bagikan</b> &#8593; lalu pilih <b>Tambah ke Layar Utama</b> agar tampil seperti aplikasi.</div>',
    '</section>',
    '<section id="v-riwayat" class="view"><div style="font-size:18px;font-weight:800">Riwayat Presensi</div><div id="histList" style="display:flex;flex-direction:column;gap:10px"></div></section>',
    '<section id="v-pengaturan" class="view"><div style="font-size:18px;font-weight:800">Profil Pegawai</div><div class="card">',
    '<div class="field"><label>NIP Pegawai</label><input id="iNip"></div>',
    '<div class="field"><label>Nama Pegawai</label><input id="iNama"></div>',
    '<div class="field"><label>Jabatan</label><input id="iJab"></div>',
    '<div class="field"><label>Bidang / Unit</label><input id="iDiv"></div>',
    '<button class="btn btn-navy" onclick="saveProf()">Simpan Profil Pegawai</button>',
    '</div></section></div>',
    '<nav class="nav"><div class="nav-in"><button class="active" data-v="beranda" onclick="go(\'beranda\')">Beranda</button><button data-v="riwayat" onclick="go(\'riwayat\')">Riwayat</button><button data-v="pengaturan" onclick="go(\'pengaturan\')">Profil</button></div></nav>',
    '<div id="selfieMod" class="modal">',
    '<div style="display:flex;justify-content:space-between;align-items:center"><b id="mTitle" style="font-size:16px">Verifikasi Selfie &amp; GPS</b><button class="btn-outline" style="padding:8px 14px;border-radius:10px;border:none;font-weight:700" onclick="closeModal()">Tutup</button></div>',
    '<div id="mGps" style="font-size:12px;background:rgba(255,255,255,.14);padding:10px 12px;border-radius:12px">Memindai GPS...</div>',
    '<div class="preview"><img id="mImg" style="display:none"><span id="mPh" style="font-size:13px;opacity:.8;padding:20px;text-align:center">Ketuk Ambil Foto Selfie untuk membuka kamera depan HP</span></div>',
    '<input type="file" id="camInput" accept="image/*" capture="user" style="display:none" onchange="onCamFile(event)">',
    '<input id="mNote" placeholder="Catatan opsional (mis. Apel Pagi / Tugas Luar)" style="min-height:46px;border-radius:12px;border:1px solid rgba(255,255,255,.35);background:rgba(255,255,255,.1);color:#fff;padding:10px 12px;font-family:inherit">',
    '<button class="btn btn-gold" onclick="document.getElementById(\'camInput\').click()">Ambil Foto Selfie</button>',
    '<button id="mSend" class="btn btn-emerald" disabled onclick="sendAbsen()">Kirim Presensi ke Sheets</button>',
    '</div>',
    '<div id="toast" class="toast"></div>',
    '<script>',
    'var KEY="absenku_gas_peg_v1",API_KEY="",NEEDS_AUTH=' + (needsAuth ? 'true' : 'false') + ';',
    'var prof=JSON.parse(localStorage.getItem(KEY)||"{}");if(!prof.nip)prof={nip:"198501012010011001",nama:"Pegawai Satpol PP",jabatan:"Polisi Pamong Praja",divisi:"Satpol PP Prov. Sulteng"};',
    'var cfg={officeName:"Satuan Polisi Pamong Praja Prov. Sulteng",latitude:-0.897553,longitude:119.878073,radiusMeters:100,workStart:"08:00",workEnd:"16:00",lateToleranceMinutes:15,workDays:"Senin - Jumat"};',
    'var gps=null,dist=0,inside=false,recs=[],aType="MASUK",photoB64="";',
    'window.addEventListener("DOMContentLoaded",function(){if(NEEDS_AUTH){API_KEY=prompt("Masukkan API Secret:")||"";}renderProf();setInterval(tick,1000);tick();scanGps();loadCfg();});',
    'function tick(){var d=new Date();document.getElementById("clk").textContent=d.toTimeString().slice(0,8)+" WITA";}',
    'function go(v){document.querySelectorAll(".view").forEach(function(e){e.classList.remove("active")});document.querySelectorAll(".nav button").forEach(function(b){b.classList.remove("active")});document.getElementById("v-"+v).classList.add("active");document.querySelector(".nav button[data-v="+v+"]").classList.add("active");if(v==="riwayat")loadHist();}',
    'function renderProf(){document.getElementById("pAv").textContent=(prof.nama||"PE").slice(0,2).toUpperCase();document.getElementById("pNm").textContent=prof.nama;document.getElementById("pNp").textContent="NIP. "+prof.nip;document.getElementById("pDv").textContent=prof.jabatan+" • "+prof.divisi;document.getElementById("iNip").value=prof.nip;document.getElementById("iNama").value=prof.nama;document.getElementById("iJab").value=prof.jabatan;document.getElementById("iDiv").value=prof.divisi;}',
    'function saveProf(){prof={nip:document.getElementById("iNip").value.trim()||"198501012010011001",nama:document.getElementById("iNama").value.trim()||"Pegawai",jabatan:document.getElementById("iJab").value.trim()||"Polisi Pamong Praja",divisi:document.getElementById("iDiv").value.trim()||"Satpol PP Prov. Sulteng"};localStorage.setItem(KEY,JSON.stringify(prof));renderProf();loadHist();msg("Profil disimpan.");}',
    'function loadCfg(){google.script.run.withSuccessHandler(function(res){if(res&&res.ok&&res.officeConfig){cfg=res.officeConfig;document.getElementById("ofc").textContent=cfg.officeName.toUpperCase();document.getElementById("shf").textContent=cfg.workStart+" - "+cfg.workEnd;document.getElementById("radInfo").textContent="Radius "+cfg.radiusMeters+"m • Ketuk untuk segarkan GPS";if(gps)calcDist();}loadHist();}).webGetPegawaiConfig(API_KEY);}',
    'function loadHist(){google.script.run.withSuccessHandler(function(res){if(res&&res.ok){recs=res.records||[];renderHist();}}).webGetPegawaiHistory({apiKey:API_KEY,nip:prof.nip});}',
    'function localDate(){var d=new Date();return d.getFullYear()+"-"+String(d.getMonth()+1).padStart(2,"0")+"-"+String(d.getDate()).padStart(2,"0");}',
    'function renderHist(){var td=localDate(),tIn=null,tOut=null;recs.forEach(function(r){if(r.date===td&&r.type==="MASUK"&&!tIn)tIn=r;if(r.date===td&&r.type==="PULANG"&&!tOut)tOut=r;});document.getElementById("tIn").textContent=tIn?tIn.time.slice(0,5):"--:--";document.getElementById("tOut").textContent=tOut?tOut.time.slice(0,5):"--:--";aType=tIn?"PULANG":"MASUK";var btn=document.getElementById("ctaBtn");btn.textContent=tIn?(tOut?"Presensi Ulang (Selfie & GPS)":"Check-Out Pulang (Selfie & GPS)"):"Check-In Masuk (Selfie & GPS)";btn.className="btn "+(tIn?"btn-emerald":"btn-navy");var mp=td.slice(0,7),days={};recs.forEach(function(r){if(r.date.indexOf(mp)===0&&r.type==="MASUK")days[r.date]=1;});var dc=Object.keys(days).length,now=new Date(),wd=0;for(var k=1;k<=now.getDate();k++){var dw=new Date(now.getFullYear(),now.getMonth(),k).getDay();if(dw!==0&&dw!==6)wd++;}wd=Math.max(1,wd);document.getElementById("pct").textContent=Math.min(100,Math.round(dc*100/wd))+"%";var el=document.getElementById("histList");if(!recs.length){el.innerHTML="<div class=\\"card\\" style=\\"text-align:center;color:var(--muted)\\">Belum ada riwayat presensi.</div>";return;}el.innerHTML=recs.map(function(r){var cls=r.attendanceStatus==="TEPAT_WAKTU"?"ok":(r.attendanceStatus==="TERLAMBAT"?"warn":"nv");return "<div class=\\"card\\"><div style=\\"display:flex;justify-content:space-between;margin-bottom:4px\\"><span class=\\"pill nv\\">"+esc(r.type)+"</span><span class=\\"pill "+cls+"\\">"+esc(r.attendanceStatus.replace("_"," "))+"</span></div><div class=\\"mono\\" style=\\"font-weight:700;font-size:13px\\">"+esc(r.date)+" • "+esc(r.time)+"</div><div style=\\"font-size:11.5px;color:var(--muted)\\">"+Math.round(r.distanceMeters||0)+"m ("+(r.insideRadius?"Dalam Radius":"Luar Radius")+")</div></div>";}).join("");}',
    'function hav(a,b,c,d){var R=6371000,r=Math.PI/180,dL=(c-a)*r,dN=(d-b)*r,x=Math.sin(dL/2)*Math.sin(dL/2)+Math.cos(a*r)*Math.cos(c*r)*Math.sin(dN/2)*Math.sin(dN/2);return R*2*Math.atan2(Math.sqrt(x),Math.sqrt(1-x));}',
    'function calcDist(){dist=hav(gps.latitude,gps.longitude,Number(cfg.latitude),Number(cfg.longitude));inside=dist<=Number(cfg.radiusMeters||100);var t=Math.round(dist)+"m ("+(inside?"Dalam Radius":"Luar Radius - Dikunci")+")";document.getElementById("gpsTxt").textContent=t;document.getElementById("gpsTxt").style.color=inside?"#6EE7B7":"#FCA5A5";document.getElementById("tDst").textContent=Math.round(dist)+"m";document.getElementById("mGps").textContent="GPS: "+t+" • Maks "+cfg.radiusMeters+"m • Akurasi ±"+Math.round(gps.accuracy||0)+"m";var cb=document.getElementById("ctaBtn");if(cb)cb.disabled=!inside;var ms=document.getElementById("mSend");if(ms)ms.disabled=!(inside&&photoB64);}',
    'function scanGps(){if(!navigator.geolocation){document.getElementById("gpsTxt").textContent="GPS tidak didukung browser";return;}navigator.geolocation.getCurrentPosition(function(p){gps=p.coords;calcDist();},function(){document.getElementById("gpsTxt").textContent="Izin GPS ditolak / gagal";var cb=document.getElementById("ctaBtn");if(cb)cb.disabled=true;},{enableHighAccuracy:true,timeout:12000});}',
    'function openModal(){if(!gps){msg("Tunggu sinyal GPS aktif dulu.");scanGps();return;}if(!inside){msg("Di luar lokasi dashboard ("+Math.round(dist)+"m, maks "+cfg.radiusMeters+"m).");return;}photoB64="";document.getElementById("mImg").style.display="none";document.getElementById("mPh").style.display="block";document.getElementById("mSend").disabled=true;document.getElementById("mNote").value="";document.getElementById("mTitle").textContent=aType==="PULANG"?"Check-Out Pulang":"Check-In Masuk";document.getElementById("selfieMod").classList.add("show");scanGps();}',
    'function closeModal(){document.getElementById("selfieMod").classList.remove("show");}',
    'function onCamFile(e){var f=e.target.files&&e.target.files[0];if(!f)return;var rd=new FileReader();rd.onload=function(){var im=new Image();im.onload=function(){var s=Math.min(1,600/im.width),cv=document.createElement("canvas");cv.width=Math.round(im.width*s);cv.height=Math.round(im.height*s);cv.getContext("2d").drawImage(im,0,0,cv.width,cv.height);photoB64=cv.toDataURL("image/jpeg",0.72);document.getElementById("mImg").src=photoB64;document.getElementById("mImg").style.display="block";document.getElementById("mPh").style.display="none";document.getElementById("mSend").disabled=!inside;};im.src=rd.result;};rd.readAsDataURL(f);}',
    'function sendAbsen(){if(!photoB64){msg("Ambil foto selfie dulu.");return;}if(!gps||!inside){msg("Presensi hanya bisa dilakukan di lokasi dashboard.");return;}var b=document.getElementById("mSend");b.disabled=true;b.textContent="Mengirim...";var now=new Date(),dt=localDate(),tm=now.toTimeString().slice(0,8);google.script.run.withSuccessHandler(function(res){b.disabled=!inside;b.textContent="Kirim Presensi ke Sheets";if(res&&res.ok){closeModal();msg("Presensi terkirim ke Google Sheets!");loadHist();}else{msg((res&&res.message)||"Presensi ditolak server.");}}).withFailureHandler(function(err){b.disabled=!inside;b.textContent="Kirim Presensi ke Sheets";msg("Error: "+err.message);}).webSubmitAttendance({apiKey:API_KEY,type:aType,date:dt,time:tm,nip:prof.nip,nama:prof.nama,jabatan:prof.jabatan,divisi:prof.divisi,latitude:gps.latitude,longitude:gps.longitude,distanceMeters:dist,insideRadius:inside,selfieBase64:photoB64,note:document.getElementById("mNote").value.trim()});}',
    'function msg(t){var e=document.getElementById("toast");e.textContent=t;e.style.display="block";setTimeout(function(){e.style.display="none";},3800);}',
    'function esc(s){return String(s||"").replace(/&/g,"&amp;").replace(/</g,"&lt;").replace(/>/g,"&gt;").replace(/"/g,"&quot;");}',
    '</script></body></html>'
  ].join('\n');
}
""".trimIndent()
}
