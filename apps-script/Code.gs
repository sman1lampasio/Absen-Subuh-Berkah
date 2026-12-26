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
const SHEET_IZIN = 'Izin_Cuti_DL';
const SHEET_LIBUR = 'Hari_Libur';
const DRIVE_FOLDER_NAME = 'AbsenKu_Selfies_SatpolPP';
const DEFAULT_OFFICE_NAME = 'Kantor Satpol PP Prov. Sulteng';
const SATPOL_LOGO_DATA_URI_ = 'data:image/png;base64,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';

const HOLIDAY_SEED_VERSION_ = '2027_v1';

const DEFAULT_HOLIDAYS_2027_ = [
  { tanggal: '2027-01-01', nama: 'Tahun Baru 2027 Masehi', jenis: 'NASIONAL' },
  { tanggal: '2027-01-05', nama: 'Isra Mikraj Nabi Muhammad SAW 1448 Hijriah', jenis: 'NASIONAL' },
  { tanggal: '2027-02-05', nama: 'Cuti Bersama Tahun Baru Imlek 2578 Kongzili', jenis: 'CUTI_BERSAMA' },
  { tanggal: '2027-02-06', nama: 'Tahun Baru Imlek 2578 Kongzili', jenis: 'NASIONAL' },
  { tanggal: '2027-03-08', nama: 'Hari Suci Nyepi (Tahun Baru Saka 1949)', jenis: 'NASIONAL' },
  { tanggal: '2027-03-09', nama: 'Cuti Bersama Hari Raya Idul Fitri 1448 H', jenis: 'CUTI_BERSAMA' },
  { tanggal: '2027-03-10', nama: 'Hari Raya Idul Fitri 1448 Hijriah', jenis: 'NASIONAL' },
  { tanggal: '2027-03-11', nama: 'Hari Raya Idul Fitri 1448 Hijriah', jenis: 'NASIONAL' },
  { tanggal: '2027-03-12', nama: 'Cuti Bersama Hari Raya Idul Fitri 1448 H', jenis: 'CUTI_BERSAMA' },
  { tanggal: '2027-03-15', nama: 'Cuti Bersama Hari Raya Idul Fitri 1448 H', jenis: 'CUTI_BERSAMA' },
  { tanggal: '2027-03-25', nama: 'Cuti Bersama Wafat Yesus Kristus', jenis: 'CUTI_BERSAMA' },
  { tanggal: '2027-03-26', nama: 'Wafat Yesus Kristus', jenis: 'NASIONAL' },
  { tanggal: '2027-03-28', nama: 'Kebangkitan Yesus Kristus (Paskah)', jenis: 'NASIONAL' },
  { tanggal: '2027-05-01', nama: 'Hari Buruh Internasional', jenis: 'NASIONAL' },
  { tanggal: '2027-05-06', nama: 'Kenaikan Yesus Kristus', jenis: 'NASIONAL' },
  { tanggal: '2027-05-17', nama: 'Hari Raya Idul Adha 1448 Hijriah', jenis: 'NASIONAL' },
  { tanggal: '2027-05-18', nama: 'Cuti Bersama Hari Raya Idul Adha 1448 H', jenis: 'CUTI_BERSAMA' },
  { tanggal: '2027-05-19', nama: 'Cuti Bersama Hari Raya Waisak 2571 BE', jenis: 'CUTI_BERSAMA' },
  { tanggal: '2027-05-20', nama: 'Hari Raya Waisak 2571 BE', jenis: 'NASIONAL' },
  { tanggal: '2027-06-01', nama: 'Hari Lahir Pancasila', jenis: 'NASIONAL' },
  { tanggal: '2027-06-06', nama: 'Tahun Baru Islam 1 Muharam 1449 Hijriah', jenis: 'NASIONAL' },
  { tanggal: '2027-08-15', nama: 'Maulid Nabi Muhammad SAW 1449 Hijriah', jenis: 'NASIONAL' },
  { tanggal: '2027-08-17', nama: 'Hari Proklamasi Kemerdekaan RI', jenis: 'NASIONAL' },
  { tanggal: '2027-12-24', nama: 'Cuti Bersama Hari Raya Natal', jenis: 'CUTI_BERSAMA' },
  { tanggal: '2027-12-25', nama: 'Hari Raya Natal', jenis: 'NASIONAL' },
  { tanggal: '2027-12-26', nama: 'Isra Mikraj Nabi Muhammad SAW 1449 Hijriah', jenis: 'NASIONAL' }
];

function normalizeOfficeName_(val, fallback) {
  const fb = fallback || DEFAULT_OFFICE_NAME;
  const s = String(val || '').trim();
  if (!s) return fb;
  if (s.toLowerCase() === 'kantor pusat') return DEFAULT_OFFICE_NAME;
  return s.replace(/kantor\s+pusat/gi, 'Kantor Satpol PP Prov. Sulteng');
}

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
    pegawai.appendRow([
      'nip', 'nama', 'jabatan', 'divisi', 'shift_mulai', 'shift_selesai', 'aktif',
      'lokasi_nama', 'latitude', 'longitude', 'radius_meters', 'toleransi_menit', 'hari_kerja',
      'device_id', 'device_info', 'device_bound_at'
    ]);
    pegawai.setFrozenRows(1);
  } else {
    ensurePegawaiHeaders_(pegawai);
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
    pengaturan.appendRow(['weekend_holiday', 'YA']);
    pengaturan.appendRow(['subuh_berkah_enabled', 'TIDAK']);
    pengaturan.appendRow(['subuh_berkah_start', '04:30']);
    pengaturan.appendRow(['subuh_berkah_end', '06:00']);
    pengaturan.appendRow(['subuh_berkah_note', 'Sholat Subuh Berjamaah']);
    pengaturan.setFrozenRows(1);
  } else {
    const pRows = pengaturan.getDataRange().getValues();
    let hasWeekendKey = false;
    let hasSubuhEnabled = false;
    let hasSubuhStart = false;
    let hasSubuhEnd = false;
    let hasSubuhNote = false;
    for (let i = 1; i < pRows.length; i++) {
      const k = String(pRows[i][0]).trim();
      if (k === 'office_name') {
        const curName = String(pRows[i][1] || '').trim();
        const fixedName = normalizeOfficeName_(curName, DEFAULT_OFFICE_NAME);
        if (fixedName !== curName) pengaturan.getRange(i + 1, 2).setValue(fixedName);
      } else if (k === 'weekend_holiday') {
        hasWeekendKey = true;
      } else if (k === 'subuh_berkah_enabled') {
        hasSubuhEnabled = true;
      } else if (k === 'subuh_berkah_start') {
        hasSubuhStart = true;
      } else if (k === 'subuh_berkah_end') {
        hasSubuhEnd = true;
      } else if (k === 'subuh_berkah_note') {
        hasSubuhNote = true;
      }
    }
    if (!hasWeekendKey) {
      pengaturan.appendRow(['weekend_holiday', 'YA']);
    }
    if (!hasSubuhEnabled) {
      pengaturan.appendRow(['subuh_berkah_enabled', 'TIDAK']);
    }
    if (!hasSubuhStart) {
      const nr1 = pengaturan.getLastRow() + 1;
      pengaturan.getRange(nr1, 1).setValue('subuh_berkah_start');
      pengaturan.getRange(nr1, 2).setNumberFormat('@').setValue('04:30');
    }
    if (!hasSubuhEnd) {
      const nr2 = pengaturan.getLastRow() + 1;
      pengaturan.getRange(nr2, 1).setValue('subuh_berkah_end');
      pengaturan.getRange(nr2, 2).setNumberFormat('@').setValue('06:00');
    }
    if (!hasSubuhNote) {
      pengaturan.appendRow(['subuh_berkah_note', 'Sholat Subuh Berjamaah']);
    }
  }

  let izin = ss.getSheetByName(SHEET_IZIN);
  if (!izin) {
    izin = ss.insertSheet(SHEET_IZIN);
    izin.appendRow(['id', 'nip', 'nama', 'jenis', 'mulai', 'selesai', 'keterangan', 'status', 'created_at']);
    izin.setFrozenRows(1);
  }

  let libur = ss.getSheetByName(SHEET_LIBUR);
  if (!libur) {
    libur = ss.insertSheet(SHEET_LIBUR);
    libur.appendRow(['id', 'tanggal', 'nama', 'jenis', 'status', 'created_at']);
    libur.setFrozenRows(1);
    seedNationalHolidays2027_(libur);
    writeSettingValue_(pengaturan, 'holiday_seed_version', HOLIDAY_SEED_VERSION_);
  } else if (readSettingValue_(pengaturan, 'holiday_seed_version') !== HOLIDAY_SEED_VERSION_) {
    replaceLegacy2026With2027_(libur);
    writeSettingValue_(pengaturan, 'holiday_seed_version', HOLIDAY_SEED_VERSION_);
  }

  return { ss, absensi, pegawai, pengaturan, izin, libur };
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

/* ============================================================================
 * AUTENTIKASI KHUSUS DASHBOARD ADMIN (TERPISAH DARI ABSENSI PEGAWAI)
 * ========================================================================== */

function hashAdminPassword_(password, salt) {
  const raw = String(salt || '') + ':' + String(password || '');
  const bytes = Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, raw, Utilities.Charset.UTF_8);
  let out = '';
  for (let i = 0; i < bytes.length; i++) {
    const b = (bytes[i] + 256) % 256;
    out += (b < 16 ? '0' : '') + b.toString(16);
  }
  return out;
}

function safeEqualStr_(a, b) {
  const s1 = String(a || '');
  const s2 = String(b || '');
  if (s1.length !== s2.length) return false;
  let diff = 0;
  for (let i = 0; i < s1.length; i++) {
    diff |= (s1.charCodeAt(i) ^ s2.charCodeAt(i));
  }
  return diff === 0;
}

function getAdminAccountInfo_() {
  const props = PropertiesService.getScriptProperties();
  const username = String(props.getProperty('ADMIN_USERNAME') || 'admin').trim() || 'admin';
  const hash = String(props.getProperty('ADMIN_PASSWORD_HASH') || '').trim();
  const salt = String(props.getProperty('ADMIN_PASSWORD_SALT') || '').trim();
  const plainFallback = String(props.getProperty('ADMIN_PASSWORD') || '').trim();
  const configured = Boolean((hash && salt) || plainFallback);
  return { username, hash, salt, plainFallback, configured };
}

function verifyAdminCredentials_(username, password) {
  const acc = getAdminAccountInfo_();
  if (!acc.configured) return false;
  const userOk = String(username || '').trim().toLowerCase() === acc.username.toLowerCase();
  if (!userOk) return false;
  if (acc.hash && acc.salt) {
    return safeEqualStr_(hashAdminPassword_(password, acc.salt), acc.hash);
  }
  return safeEqualStr_(String(password || ''), acc.plainFallback);
}

function getSessionSecret_() {
  const props = PropertiesService.getScriptProperties();
  let sec = String(props.getProperty('ADMIN_SESSION_SECRET') || '').trim();
  if (!sec) {
    sec = Utilities.getUuid().replace(/-/g, '') + Utilities.getUuid().replace(/-/g, '');
    props.setProperty('ADMIN_SESSION_SECRET', sec);
  }
  return sec;
}

function signAdminSessionPayload_(userB64, expEpoch, acc) {
  const sec = getSessionSecret_();
  const pwMark = String(acc.hash || acc.plainFallback || '');
  const sigInput = userB64 + '.' + String(expEpoch) + '.' + sec + '.' + pwMark;
  const bytes = Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, sigInput, Utilities.Charset.UTF_8);
  let out = '';
  for (let i = 0; i < bytes.length; i++) {
    const b = (bytes[i] + 256) % 256;
    out += (b < 16 ? '0' : '') + b.toString(16);
  }
  return out;
}

function toSafeHex_(str) {
  const bytes = Utilities.newBlob(String(str || ''), 'text/plain').getBytes();
  let out = '';
  for (let i = 0; i < bytes.length; i++) {
    const b = (bytes[i] + 256) % 256;
    out += (b < 16 ? '0' : '') + b.toString(16);
  }
  return out;
}

function fromSafeHex_(hex) {
  const h = String(hex || '').trim();
  if (!h || (h.length % 2) !== 0) return '';
  for (let c = 0; c < h.length; c++) {
    const code = h.charCodeAt(c);
    const ok = (code >= 48 && code <= 57) || (code >= 65 && code <= 70) || (code >= 97 && code <= 102);
    if (!ok) return '';
  }
  const bytes = [];
  for (let i = 0; i < h.length; i += 2) {
    let v = parseInt(h.slice(i, i + 2), 16);
    if (v > 127) v -= 256;
    bytes.push(v);
  }
  return Utilities.newBlob(bytes).getDataAsString('UTF-8');
}

function createAdminSession_(username) {
  const uname = String(username || 'admin').trim() || 'admin';
  const acc = getAdminAccountInfo_();
  const exp = Math.floor(Date.now() / 1000) + 21600;
  const userHex = toSafeHex_(uname);
  const sig = signAdminSessionPayload_(userHex, exp, acc);
  const token = userHex + '.' + String(exp) + '.' + sig;
  try {
    const cache = CacheService.getScriptCache();
    if (cache) cache.put('adm_sess_' + token.slice(-32), uname, 21600);
  } catch (e) {}
  return token;
}

function getAdminSessionUser_(token) {
  const t = String(token || '').trim();
  if (!t || t.length < 16) return '';
  try {
    const cache = CacheService.getScriptCache();
    if (cache && cache.get('adm_rev_' + t.slice(-32))) return '';
  } catch (e) {}
  const parts = t.split('.');
  if (parts.length === 3) {
    const userHex = parts[0];
    const exp = Number(parts[1]);
    const sig = parts[2];
    if (!isFinite(exp) || exp < Math.floor(Date.now() / 1000)) return '';
    const acc = getAdminAccountInfo_();
    if (!acc.configured) return '';
    const expected = signAdminSessionPayload_(userHex, exp, acc);
    if (!safeEqualStr_(sig, expected)) return '';
    const decoded = fromSafeHex_(userHex);
    return decoded || acc.username;
  }
  try {
    const cache = CacheService.getScriptCache();
    if (!cache) return '';
    return String(cache.get('adm_sess_' + t) || '');
  } catch (e) {
    return '';
  }
}

function clearAdminSession_(token) {
  const t = String(token || '').trim();
  if (!t) return;
  try {
    const cache = CacheService.getScriptCache();
    if (cache) {
      cache.remove('adm_sess_' + t);
      cache.remove('adm_sess_' + t.slice(-32));
      cache.put('adm_rev_' + t.slice(-32), '1', 21600);
    }
  } catch (e) {}
}

function safeNum_(val, fallback) {
  const fb = (typeof fallback === 'number' && isFinite(fallback)) ? fallback : 0;
  if (typeof val === 'number') return isFinite(val) ? val : fb;
  const s = String(val === undefined || val === null ? '' : val).trim().replace(',', '.').replace(/[^0-9.\-]/g, '');
  if (!s) return fb;
  const n = Number(s);
  return isFinite(n) ? n : fb;
}

function isAdminAuthorized_(token, apiKey) {
  if (getAdminSessionUser_(token)) return true;
  if (isApiSecretRequired() && validateApiKey(apiKey)) return true;
  return false;
}

function isAdminRestAuthorized_(token, apiKey) {
  if (getAdminSessionUser_(token)) return true;
  if (isApiSecretRequired()) return validateApiKey(apiKey);
  return !getAdminAccountInfo_().configured;
}

function extractAuthPair_(arg) {
  if (typeof arg === 'string') {
    return { token: arg, apiKey: arg };
  }
  if (arg && typeof arg === 'object') {
    return {
      token: String(arg.adminToken || arg.token || '').trim(),
      apiKey: String(arg.apiKey || '').trim()
    };
  }
  return { token: '', apiKey: '' };
}

function webGetAdminAuthState() {
  const acc = getAdminAccountInfo_();
  return {
    ok: true,
    configured: acc.configured,
    needsSetup: !acc.configured,
    requiresApiSecretOnSetup: isApiSecretRequired()
  };
}

function webSetupAdmin(payload) {
  const p = payload || {};
  const acc = getAdminAccountInfo_();
  if (acc.configured) {
    return { ok: false, message: 'Akun admin sudah aktif. Silakan masuk menggunakan username & password.' };
  }
  if (isApiSecretRequired() && !validateApiKey(p.apiKey || '')) {
    return { ok: false, message: 'API Secret tidak valid untuk aktivasi admin pertama.' };
  }
  const username = String(p.username || '').trim();
  const password = String(p.password || '');
  if (username.length < 3) {
    return { ok: false, message: 'Username minimal 3 karakter.' };
  }
  if (password.length < 6) {
    return { ok: false, message: 'Password minimal 6 karakter.' };
  }
  if (p.confirmPassword !== undefined && password !== String(p.confirmPassword)) {
    return { ok: false, message: 'Konfirmasi password tidak cocok.' };
  }
  const salt = Utilities.getUuid();
  const hash = hashAdminPassword_(password, salt);
  const props = PropertiesService.getScriptProperties();
  props.setProperty('ADMIN_USERNAME', username);
  props.setProperty('ADMIN_PASSWORD_SALT', salt);
  props.setProperty('ADMIN_PASSWORD_HASH', hash);
  props.deleteProperty('ADMIN_PASSWORD');
  const token = createAdminSession_(username);
  return {
    ok: true,
    token: token,
    username: username,
    message: 'Akun admin berhasil dibuat.'
  };
}

function webAdminLogin(payload) {
  const p = payload || {};
  const acc = getAdminAccountInfo_();
  if (!acc.configured) {
    return { ok: false, needsSetup: true, message: 'Akun admin belum dibuat. Silakan buat akun terlebih dahulu.' };
  }
  const cache = CacheService.getScriptCache();
  const failKey = 'adm_login_fail';
  const fails = Number((cache && cache.get(failKey)) || 0);
  if (fails >= 8) {
    return { ok: false, message: 'Terlalu banyak percobaan gagal. Tunggu 5 menit lalu coba lagi.' };
  }
  const username = String(p.username || '').trim();
  const password = String(p.password || '');
  if (!username || !password) {
    return { ok: false, message: 'Username dan password wajib diisi.' };
  }
  if (!verifyAdminCredentials_(username, password)) {
    if (cache) cache.put(failKey, String(fails + 1), 300);
    return { ok: false, message: 'Username atau password salah.' };
  }
  if (cache) cache.remove(failKey);
  const token = createAdminSession_(acc.username);
  return {
    ok: true,
    token: token,
    username: acc.username,
    message: 'Login berhasil.'
  };
}

function webAdminLogout(token) {
  clearAdminSession_(token);
  return { ok: true, message: 'Berhasil keluar dari Dashboard.' };
}

function webChangeAdminPassword(payload) {
  const p = payload || {};
  const auth = extractAuthPair_(p);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi login berakhir. Silakan masuk kembali.' };
  }
  const acc = getAdminAccountInfo_();
  const oldPass = String(p.oldPassword || '');
  const newPass = String(p.newPassword || '');
  const newUser = String(p.newUsername || acc.username).trim();
  if (acc.configured && !verifyAdminCredentials_(acc.username, oldPass)) {
    return { ok: false, message: 'Password lama salah.' };
  }
  if (newUser.length < 3) {
    return { ok: false, message: 'Username baru minimal 3 karakter.' };
  }
  if (newPass.length < 6) {
    return { ok: false, message: 'Password baru minimal 6 karakter.' };
  }
  const salt = Utilities.getUuid();
  const hash = hashAdminPassword_(newPass, salt);
  const props = PropertiesService.getScriptProperties();
  props.setProperty('ADMIN_USERNAME', newUser);
  props.setProperty('ADMIN_PASSWORD_SALT', salt);
  props.setProperty('ADMIN_PASSWORD_HASH', hash);
  props.deleteProperty('ADMIN_PASSWORD');
  clearAdminSession_(auth.token);
  const newToken = createAdminSession_(newUser);
  return {
    ok: true,
    token: newToken,
    username: newUser,
    message: 'Akun admin berhasil diperbarui.'
  };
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
    const { ss, absensi, pegawai, pengaturan, izin, libur } = getOrCreateSheets();

    if (action === 'ping') {
      return jsonResponse({
        ok: true,
        message: 'Terhubung ke Google Sheets',
        spreadsheetName: ss.getName(),
        serverTime: new Date().toISOString()
      });
    }

    if (action === 'dashboard') {
      if (!isAdminRestAuthorized_(params.adminToken || '', params.apiKey || '')) {
        return jsonResponse({ ok: false, requiresAuth: true, message: 'Login admin diperlukan untuk mengakses dashboard.' });
      }
      const targetDate = params.date || Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
      return jsonResponse(buildDashboard(absensi, pegawai, pengaturan, targetDate));
    }

    if (action === 'history') {
      const nip = String(params.nip || '').trim();
      if (nip && params.deviceId) {
        const devCheck = verifyOrBindEmployeeDevice_(pegawai, nip, params.deviceId, params.deviceInfo || '', {}, false);
        if (!devCheck.ok) return jsonResponse(devCheck);
      }
      return jsonResponse(buildEmployeeHistory(absensi, nip));
    }

    if (action === 'login') {
      const nip = String(params.nip || '').trim();
      const devId = String(params.deviceId || '').trim();
      const devInfo = String(params.deviceInfo || '').trim();
      if (!nip) return jsonResponse({ ok: false, message: 'NIP pegawai wajib diisi.' });
      if (!devId) return jsonResponse({ ok: false, message: 'ID perangkat tidak terdeteksi.' });
      const devCheck = verifyOrBindEmployeeDevice_(pegawai, nip, devId, devInfo, {
        nama: params.nama || '',
        jabatan: params.jabatan || '',
        divisi: params.divisi || ''
      }, false);
      if (!devCheck.ok) return jsonResponse(devCheck);
      const today = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
      const cfg = resolveEmployeeConfig_(pegawai, pengaturan, nip, today, izin, libur);
      return jsonResponse({
        ok: true,
        message: devCheck.bound ? 'Login berhasil. Perangkat ini kini terdaftar untuk NIP Anda.' : 'Login berhasil.',
        officeConfig: cfg
      });
    }

    if (action === 'config') {
      const nip = String(params.nip || '').trim();
      if (nip && params.deviceId) {
        const devCheck = verifyOrBindEmployeeDevice_(pegawai, nip, params.deviceId, params.deviceInfo || '', {}, false);
        if (!devCheck.ok) return jsonResponse(devCheck);
      }
      const today = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
      return jsonResponse({ ok: true, officeConfig: resolveEmployeeConfig_(pegawai, pengaturan, nip, today, izin, libur) });
    }

    if (action === 'employees') {
      return jsonResponse({ ok: true, employees: listEmployees_(pegawai, readOfficeConfig(pengaturan)) });
    }

    if (action === 'leaves') {
      return jsonResponse({ ok: true, leaves: listLeaves_(izin) });
    }

    if (action === 'holidays') {
      return jsonResponse({
        ok: true,
        weekendHoliday: readWeekendHolidaySetting_(pengaturan),
        holidays: listHolidays_(libur)
      });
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
    const { absensi, pegawai, pengaturan, izin, libur } = getOrCreateSheets();

    if (action === 'login') {
      const nip = String(body.nip || '').trim();
      const devId = String(body.deviceId || '').trim();
      const devInfo = String(body.deviceInfo || '').trim();
      if (!nip) return jsonResponse({ ok: false, message: 'NIP pegawai wajib diisi.' });
      if (!devId) return jsonResponse({ ok: false, message: 'ID perangkat tidak terdeteksi.' });
      const devCheck = verifyOrBindEmployeeDevice_(pegawai, nip, devId, devInfo, body, false);
      if (!devCheck.ok) return jsonResponse(devCheck);
      const today = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
      const cfg = resolveEmployeeConfig_(pegawai, pengaturan, nip, today, izin, libur);
      return jsonResponse({
        ok: true,
        message: devCheck.bound ? 'Login berhasil. Perangkat ini kini terdaftar untuk NIP Anda.' : 'Login berhasil.',
        officeConfig: cfg
      });
    }

    if (action === 'checkin' || action === 'checkout' || action === 'subuh_berkah') {
      const id = body.id || Utilities.getUuid();
      const tz = Session.getScriptTimeZone();
      const now = new Date();
      const dateStr = body.date || Utilities.formatDate(now, tz, 'yyyy-MM-dd');
      const timeStr = body.time || Utilities.formatDate(now, tz, 'HH:mm:ss');
      const isSubuh = (action === 'subuh_berkah' || String(body.type || '').toUpperCase() === 'SUBUH_BERKAH');
      const tipe = isSubuh ? 'SUBUH_BERKAH' : ((action === 'checkout') ? 'PULANG' : 'MASUK');
      const cleanNip = String(body.nip || '-').trim();

      const config = resolveEmployeeConfig_(pegawai, pengaturan, cleanNip, dateStr, izin, libur);
      if (isSubuh) {
        if (!config.subuhBerkahEnabled) {
          return jsonResponse({ ok: false, message: 'Absen Subuh Berkah sedang tidak diaktifkan oleh Administrator.' });
        }
        const subuhCheck = validateSubuhWindow_(timeStr, config.subuhBerkahStart, config.subuhBerkahEnd);
        if (!subuhCheck.ok) {
          return jsonResponse({ ok: false, message: subuhCheck.message });
        }
      } else {
        if (config.isHoliday) {
          return jsonResponse({
            ok: false,
            isHoliday: true,
            message: 'Selamat Berlibur! Hari ini ' + (config.holidayName || 'Hari Libur') + '. Presensi tidak diperlukan.'
          });
        }
        if (config.isOnLeave) {
          return jsonResponse({
            ok: false,
            message: 'Presensi tidak diperlukan. Anda sedang dalam status Cuti (' + config.assignmentStart + ' s/d ' + config.assignmentEnd + ').'
          });
        }
      }
      const geo = checkGeofence_(body.latitude, body.longitude, config);
      if (!geo.ok) {
        return jsonResponse({ ok: false, message: geo.message, distanceMeters: geo.distance, insideRadius: false });
      }

      const lock = LockService.getScriptLock();
      const gotLock = lock ? lock.tryLock(10000) : false;
      try {
        if (cleanNip && cleanNip !== '-' && body.deviceId) {
          const devCheck = verifyOrBindEmployeeDevice_(pegawai, cleanNip, body.deviceId, body.deviceInfo || '', body, true);
          if (!devCheck.ok) return jsonResponse(devCheck);
        }
        const dup = findExistingAttendance_(absensi, cleanNip, dateStr, tipe);
        if (dup) {
          const lbl = isSubuh ? 'Subuh Berkah' : (tipe === 'PULANG' ? 'Check-Out Pulang' : 'Check-In Masuk');
          return jsonResponse({
            ok: false,
            duplicate: true,
            message: 'Anda sudah melakukan presensi ' + lbl + ' hari ini (' + dup.time + '). Presensi hanya dapat dilakukan 1 kali per hari.'
          });
        }

        let selfieUrl = body.selfieUrl || '';
        if (body.selfieBase64 && body.selfieBase64.length > 20) {
          selfieUrl = saveSelfieToDrive(body.selfieBase64, cleanNip || 'PEG', dateStr, tipe);
        }

        const isDL = Boolean(config.allowAnyLocation);
        const radiusStatus = isDL ? 'DINAS_LUAR' : 'DALAM_RADIUS';
        const attendanceStatus = isSubuh
          ? 'SUBUH_BERKAH'
          : (isDL ? (tipe === 'PULANG' ? 'PULANG' : 'DINAS_LUAR') : (body.attendanceStatus || computeStatus(tipe, timeStr, config.workStart, config.lateToleranceMinutes)));
        const finalNote = isSubuh
          ? (body.note ? ('[Subuh Berkah] ' + body.note) : (config.subuhBerkahNote ? ('[Subuh Berkah] ' + config.subuhBerkahNote) : '[Subuh Berkah]'))
          : (isDL ? (body.note ? ('[Dinas Luar] ' + body.note) : (config.assignmentNote ? ('[Dinas Luar] ' + config.assignmentNote) : '[Dinas Luar]')) : (body.note || ''));

        absensi.appendRow([
          id,
          dateStr,
          cleanNip,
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
          finalNote,
          now.toISOString()
        ]);

        ensurePegawaiRegistered(pegawai, body, config);

        return jsonResponse({
          ok: true,
          message: isDL ? 'Presensi Dinas Luar berhasil dicatat ke Google Sheets' : 'Presensi pegawai berhasil dicatat ke Google Sheets',
          record: {
            id: id,
            date: dateStr,
            nip: cleanNip,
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
            note: finalNote,
            createdAtIso: now.toISOString()
          }
        });
      } finally {
        if (gotLock && lock) lock.releaseLock();
      }
    }

    if (action === 'save_config') {
      if (!isAdminRestAuthorized_(body.adminToken || '', body.apiKey || '')) {
        return jsonResponse({ ok: false, requiresAuth: true, message: 'Login admin diperlukan.' });
      }
      saveOfficeConfig(pengaturan, body);
      return jsonResponse({
        ok: true,
        message: 'Pengaturan waktu & lokasi absensi tersimpan di Sheets.',
        officeConfig: readOfficeConfig(pengaturan)
      });
    }

    if (action === 'save_employee') {
      if (!isAdminRestAuthorized_(body.adminToken || '', body.apiKey || '')) {
        return jsonResponse({ ok: false, requiresAuth: true, message: 'Login admin diperlukan.' });
      }
      const saved = upsertEmployee_(pegawai, body);
      if (!saved.ok) return jsonResponse(saved);
      return jsonResponse({
        ok: true,
        message: saved.message,
        employees: listEmployees_(pegawai, readOfficeConfig(pengaturan))
      });
    }

    if (action === 'delete_employee') {
      if (!isAdminRestAuthorized_(body.adminToken || '', body.apiKey || '')) {
        return jsonResponse({ ok: false, requiresAuth: true, message: 'Login admin diperlukan.' });
      }
      const del = deleteEmployee_(pegawai, body.nip || '');
      if (!del.ok) return jsonResponse(del);
      return jsonResponse({
        ok: true,
        message: del.message,
        employees: listEmployees_(pegawai, readOfficeConfig(pengaturan))
      });
    }

    if (action === 'reset_device') {
      if (!isAdminRestAuthorized_(body.adminToken || '', body.apiKey || '')) {
        return jsonResponse({ ok: false, requiresAuth: true, message: 'Login admin diperlukan.' });
      }
      const rst = resetEmployeeDevice_(pegawai, body.nip || '');
      if (!rst.ok) return jsonResponse(rst);
      return jsonResponse({
        ok: true,
        message: rst.message,
        employees: listEmployees_(pegawai, readOfficeConfig(pengaturan))
      });
    }

    if (action === 'save_leave') {
      if (!isAdminRestAuthorized_(body.adminToken || '', body.apiKey || '')) {
        return jsonResponse({ ok: false, requiresAuth: true, message: 'Login admin diperlukan.' });
      }
      const sv = upsertLeave_(izin, body);
      if (!sv.ok) return jsonResponse(sv);
      return jsonResponse({ ok: true, message: sv.message, leaves: listLeaves_(izin) });
    }

    if (action === 'delete_leave') {
      if (!isAdminRestAuthorized_(body.adminToken || '', body.apiKey || '')) {
        return jsonResponse({ ok: false, requiresAuth: true, message: 'Login admin diperlukan.' });
      }
      const dl = deleteLeave_(izin, body.id || '');
      if (!dl.ok) return jsonResponse(dl);
      return jsonResponse({ ok: true, message: dl.message, leaves: listLeaves_(izin) });
    }

    return jsonResponse({ ok: false, message: 'Action POST tidak dikenal: ' + action });
  } catch (err) {
    return jsonResponse({ ok: false, message: err.toString() });
  }
}

/* ============================================================================
 * SERVER FUNCTIONS UNTUK HALAMAN WEB ADMIN (google.script.run)
 * ========================================================================== */

function webGetInitialData(authArg) {
  try {
    const auth = extractAuthPair_(authArg);
    if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
      const acc = getAdminAccountInfo_();
      return {
        ok: false,
        requiresAuth: true,
        needsSetup: !acc.configured,
        message: 'Silakan masuk ke Dashboard Admin terlebih dahulu.'
      };
    }
    const { ss, absensi, pegawai, pengaturan, izin, libur } = getOrCreateSheets();
    const tz = Session.getScriptTimeZone() || 'Asia/Makassar';
    const today = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd');
    const config = readOfficeConfig(pengaturan);
    const report = buildReportRange(absensi, today, today, 'ALL', 'ALL', '');
    const divisions = collectDivisions(absensi, pegawai);
    const employees = listEmployees_(pegawai, config);
    const leaves = listLeaves_(izin);
    const holidays = listHolidays_(libur);
    const weekendHoliday = readWeekendHolidaySetting_(pengaturan);
    const sessUser = getAdminSessionUser_(auth.token) || getAdminAccountInfo_().username;

    const payload = {
      ok: true,
      requiresAuth: false,
      adminUsername: String(sessUser || 'admin'),
      spreadsheetName: String(ss.getName() || 'Spreadsheet'),
      today: String(today),
      config: config,
      summary: report.summary,
      records: report.records,
      divisions: divisions,
      employees: employees,
      leaves: leaves,
      holidays: holidays,
      weekendHoliday: weekendHoliday
    };
    return JSON.parse(JSON.stringify(payload));
  } catch (err) {
    return {
      ok: false,
      requiresAuth: false,
      message: 'Gagal memuat data dashboard: ' + String((err && err.message) || err)
    };
  }
}

function webSaveSettings(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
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
  const auth = extractAuthPair_(params);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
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

function webGetEmployees(authArg) {
  const auth = extractAuthPair_(authArg);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { pegawai, pengaturan } = getOrCreateSheets();
  return {
    ok: true,
    employees: listEmployees_(pegawai, readOfficeConfig(pengaturan))
  };
}

function webSaveEmployee(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { pegawai, pengaturan } = getOrCreateSheets();
  const res = upsertEmployee_(pegawai, payload || {});
  if (!res.ok) return res;
  return {
    ok: true,
    message: res.message,
    employees: listEmployees_(pegawai, readOfficeConfig(pengaturan))
  };
}

function webDeleteEmployee(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { pegawai, pengaturan } = getOrCreateSheets();
  const res = deleteEmployee_(pegawai, payload && payload.nip ? payload.nip : '');
  if (!res.ok) return res;
  return {
    ok: true,
    message: res.message,
    employees: listEmployees_(pegawai, readOfficeConfig(pengaturan))
  };
}

function webResetEmployeeDevice(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { pegawai, pengaturan } = getOrCreateSheets();
  const res = resetEmployeeDevice_(pegawai, payload && payload.nip ? payload.nip : '');
  if (!res.ok) return res;
  return {
    ok: true,
    message: res.message,
    employees: listEmployees_(pegawai, readOfficeConfig(pengaturan))
  };
}

function webGetLeaves(authArg) {
  const auth = extractAuthPair_(authArg);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { izin } = getOrCreateSheets();
  return { ok: true, leaves: listLeaves_(izin) };
}

function webSaveLeave(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { izin } = getOrCreateSheets();
  const res = upsertLeave_(izin, payload || {});
  if (!res.ok) return res;
  return { ok: true, message: res.message, leaves: listLeaves_(izin) };
}

function webDeleteLeave(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { izin } = getOrCreateSheets();
  const res = deleteLeave_(izin, payload && payload.id ? payload.id : '');
  if (!res.ok) return res;
  return { ok: true, message: res.message, leaves: listLeaves_(izin) };
}

function webGetHolidays(authArg) {
  const auth = extractAuthPair_(authArg);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { libur, pengaturan } = getOrCreateSheets();
  return {
    ok: true,
    weekendHoliday: readWeekendHolidaySetting_(pengaturan),
    holidays: listHolidays_(libur)
  };
}

function webSaveHoliday(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { libur, pengaturan } = getOrCreateSheets();
  const res = upsertHoliday_(libur, payload || {});
  if (!res.ok) return res;
  return {
    ok: true,
    message: res.message,
    weekendHoliday: readWeekendHolidaySetting_(pengaturan),
    holidays: listHolidays_(libur)
  };
}

function webDeleteHoliday(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { libur, pengaturan } = getOrCreateSheets();
  const res = deleteHoliday_(libur, payload && payload.id ? payload.id : '');
  if (!res.ok) return res;
  return {
    ok: true,
    message: res.message,
    weekendHoliday: readWeekendHolidaySetting_(pengaturan),
    holidays: listHolidays_(libur)
  };
}

function webSeedNationalHolidays(authArg) {
  const auth = extractAuthPair_(authArg);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { libur, pengaturan } = getOrCreateSheets();
  const res = replaceLegacy2026With2027_(libur);
  writeSettingValue_(pengaturan, 'holiday_seed_version', HOLIDAY_SEED_VERSION_);
  let msg = 'Semua hari libur nasional & cuti bersama 2027 sudah lengkap.';
  if (res.removed > 0 && res.added > 0) {
    msg = res.removed + ' jadwal libur 2026 diganti dengan ' + res.added + ' hari libur nasional & cuti bersama 2027.';
  } else if (res.added > 0) {
    msg = res.added + ' hari libur nasional & cuti bersama 2027 berhasil ditambahkan.';
  } else if (res.removed > 0) {
    msg = res.removed + ' jadwal libur 2026 lama dibersihkan. Daftar libur 2027 sudah lengkap.';
  }
  return {
    ok: true,
    added: res.added,
    removed: res.removed,
    message: msg,
    weekendHoliday: readWeekendHolidaySetting_(pengaturan),
    holidays: listHolidays_(libur)
  };
}

function webSaveWeekendHoliday(payload) {
  const auth = extractAuthPair_(payload);
  if (!isAdminAuthorized_(auth.token, auth.apiKey)) {
    return { ok: false, requiresAuth: true, message: 'Sesi admin berakhir. Silakan login kembali.' };
  }
  const { pengaturan, libur } = getOrCreateSheets();
  const enabled = !(payload && (payload.enabled === false || String(payload.enabled).toUpperCase() === 'TIDAK' || String(payload.enabled).toUpperCase() === 'FALSE'));
  saveWeekendHolidaySetting_(pengaturan, enabled);
  return {
    ok: true,
    weekendHoliday: enabled,
    holidays: listHolidays_(libur),
    message: enabled ? 'Sabtu & Minggu diaktifkan sebagai hari libur (Selamat Berlibur).' : 'Sabtu & Minggu diatur sebagai hari kerja biasa.'
  };
}

function webPegawaiLogin(payload) {
  const p = payload || {};
  if (!validateApiKey(p.apiKey || '')) {
    return { ok: false, requiresAuth: true, message: 'API Secret tidak valid.' };
  }
  const nip = String(p.nip || '').trim();
  const devId = String(p.deviceId || '').trim();
  const devInfo = String(p.deviceInfo || '').trim();
  if (!nip) return { ok: false, message: 'NIP pegawai wajib diisi.' };
  if (!devId) return { ok: false, message: 'ID perangkat tidak terdeteksi.' };
  const { ss, pegawai, pengaturan, izin, libur } = getOrCreateSheets();
  const devCheck = verifyOrBindEmployeeDevice_(pegawai, nip, devId, devInfo, p, false);
  if (!devCheck.ok) return devCheck;
  const today = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
  return {
    ok: true,
    requiresAuth: isApiSecretRequired(),
    spreadsheetName: ss.getName(),
    message: devCheck.bound ? 'Login berhasil. Perangkat ini kini terdaftar untuk NIP Anda.' : 'Login berhasil.',
    officeConfig: resolveEmployeeConfig_(pegawai, pengaturan, nip, today, izin, libur)
  };
}

function webGetPegawaiConfig(apiKey, nip, deviceId, deviceInfo) {
  if (!validateApiKey(apiKey)) {
    return { ok: false, requiresAuth: true, message: 'API Secret tidak valid.' };
  }
  const { ss, pegawai, pengaturan, izin, libur } = getOrCreateSheets();
  const cleanNip = String(nip || '').trim();
  if (cleanNip && deviceId) {
    const devCheck = verifyOrBindEmployeeDevice_(pegawai, cleanNip, deviceId, deviceInfo || '', {}, false);
    if (!devCheck.ok) return devCheck;
  }
  const today = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
  return {
    ok: true,
    requiresAuth: isApiSecretRequired(),
    spreadsheetName: ss.getName(),
    officeConfig: resolveEmployeeConfig_(pegawai, pengaturan, cleanNip, today, izin, libur)
  };
}

function webGetPegawaiHistory(params) {
  if (!validateApiKey(params && params.apiKey)) {
    return { ok: false, message: 'API Secret tidak valid.' };
  }
  const { absensi, pegawai } = getOrCreateSheets();
  const cleanNip = String((params && params.nip) ? params.nip : '').trim();
  if (cleanNip && params && params.deviceId) {
    const devCheck = verifyOrBindEmployeeDevice_(pegawai, cleanNip, params.deviceId, params.deviceInfo || '', {}, false);
    if (!devCheck.ok) return devCheck;
  }
  return buildEmployeeHistory(absensi, cleanNip);
}

function webSubmitAttendance(body) {
  try {
    if (!validateApiKey(body && body.apiKey)) {
      return { ok: false, message: 'API Secret tidak valid.' };
    }
    const { absensi, pegawai, pengaturan, izin, libur } = getOrCreateSheets();
    const id = body.id || Utilities.getUuid();
    const tz = Session.getScriptTimeZone();
    const now = new Date();
    const dateStr = body.date || Utilities.formatDate(now, tz, 'yyyy-MM-dd');
    const timeStr = body.time || Utilities.formatDate(now, tz, 'HH:mm:ss');
    const isSubuh = (String(body.type || '').toUpperCase() === 'SUBUH_BERKAH');
    const tipe = isSubuh ? 'SUBUH_BERKAH' : ((body.type === 'PULANG') ? 'PULANG' : 'MASUK');
    const cleanNip = String(body.nip || '-').trim();

    const config = resolveEmployeeConfig_(pegawai, pengaturan, cleanNip, dateStr, izin, libur);
    if (isSubuh) {
      if (!config.subuhBerkahEnabled) {
        return { ok: false, message: 'Absen Subuh Berkah sedang tidak diaktifkan oleh Administrator.' };
      }
      const subuhCheck = validateSubuhWindow_(timeStr, config.subuhBerkahStart, config.subuhBerkahEnd);
      if (!subuhCheck.ok) {
        return { ok: false, message: subuhCheck.message };
      }
    } else {
      if (config.isHoliday) {
        return {
          ok: false,
          isHoliday: true,
          message: 'Selamat Berlibur! Hari ini ' + (config.holidayName || 'Hari Libur') + '. Presensi tidak diperlukan.'
        };
      }
      if (config.isOnLeave) {
        return {
          ok: false,
          message: 'Presensi tidak diperlukan. Anda sedang dalam status Cuti (' + config.assignmentStart + ' s/d ' + config.assignmentEnd + ').'
        };
      }
    }
    const geo = checkGeofence_(body.latitude, body.longitude, config);
    if (!geo.ok) {
      return { ok: false, message: geo.message, distanceMeters: geo.distance, insideRadius: false };
    }

    const lock = LockService.getScriptLock();
    const gotLock = lock ? lock.tryLock(10000) : false;
    try {
      if (cleanNip && cleanNip !== '-' && body.deviceId) {
        const devCheck = verifyOrBindEmployeeDevice_(pegawai, cleanNip, body.deviceId, body.deviceInfo || '', body, true);
        if (!devCheck.ok) return devCheck;
      }
      const dup = findExistingAttendance_(absensi, cleanNip, dateStr, tipe);
      if (dup) {
        const lbl = isSubuh ? 'Subuh Berkah' : (tipe === 'PULANG' ? 'Check-Out Pulang' : 'Check-In Masuk');
        return {
          ok: false,
          duplicate: true,
          message: 'Anda sudah melakukan presensi ' + lbl + ' hari ini (' + dup.time + '). Presensi hanya dapat dilakukan 1 kali per hari.'
        };
      }

      let selfieUrl = body.selfieUrl || '';
      if (body.selfieBase64 && body.selfieBase64.length > 20) {
        selfieUrl = saveSelfieToDrive(body.selfieBase64, cleanNip || 'PEG', dateStr, tipe);
      }

      const isDL = Boolean(config.allowAnyLocation);
      const radiusStatus = isDL ? 'DINAS_LUAR' : 'DALAM_RADIUS';
      const attendanceStatus = isSubuh
        ? 'SUBUH_BERKAH'
        : (isDL ? (tipe === 'PULANG' ? 'PULANG' : 'DINAS_LUAR') : (body.attendanceStatus || computeStatus(tipe, timeStr, config.workStart, config.lateToleranceMinutes)));
      const finalNote = isSubuh
        ? (body.note ? ('[Subuh Berkah] ' + body.note) : (config.subuhBerkahNote ? ('[Subuh Berkah] ' + config.subuhBerkahNote) : '[Subuh Berkah]'))
        : (isDL ? (body.note ? ('[Dinas Luar] ' + body.note) : (config.assignmentNote ? ('[Dinas Luar] ' + config.assignmentNote) : '[Dinas Luar]')) : (body.note || ''));

      absensi.appendRow([
        id, dateStr, cleanNip, body.nama || 'Pegawai',
        body.jabatan || '-', body.divisi || '-', tipe, timeStr,
        geo.lat, geo.lng, geo.distance, radiusStatus, attendanceStatus,
        selfieUrl, finalNote, now.toISOString()
      ]);
      ensurePegawaiRegistered(pegawai, body, config);

      return {
        ok: true,
        message: isDL ? 'Presensi Dinas Luar berhasil dicatat ke Google Sheets' : 'Presensi pegawai berhasil dicatat ke Google Sheets',
        record: {
          id: id, date: dateStr, nip: cleanNip, nama: body.nama || 'Pegawai',
          jabatan: body.jabatan || '-', divisi: body.divisi || '-', type: tipe, time: timeStr,
          latitude: geo.lat, longitude: geo.lng,
          distanceMeters: geo.distance, insideRadius: true,
          attendanceStatus: attendanceStatus, selfieUrl: selfieUrl, note: finalNote,
          createdAtIso: now.toISOString()
        }
      };
    } finally {
      if (gotLock && lock) lock.releaseLock();
    }
  } catch (err) {
    return { ok: false, message: err.toString() };
  }
}

function findExistingAttendance_(absensiSheet, nip, dateStr, tipe) {
  if (!absensiSheet) return null;
  const targetNip = String(nip || '').trim();
  const targetDate = String(dateStr || '').trim();
  const targetType = String(tipe || '').trim().toUpperCase();
  if (!targetNip || targetNip === '-' || !targetDate || !targetType) return null;
  const rows = absensiSheet.getDataRange().getValues();
  for (let i = 1; i < rows.length; i++) {
    const r = rows[i];
    const rDate = formatDateCell(r[1]);
    const rNip = String(r[2] || '').trim();
    const rType = String(r[6] || '').trim().toUpperCase();
    if (rDate === targetDate && rNip === targetNip && rType === targetType) {
      return {
        id: String(r[0] || ''),
        date: rDate,
        time: formatTimeCell(r[7])
      };
    }
  }
  return null;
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

function ensurePegawaiHeaders_(pegawaiSheet) {
  const expected = [
    'nip', 'nama', 'jabatan', 'divisi', 'shift_mulai', 'shift_selesai', 'aktif',
    'lokasi_nama', 'latitude', 'longitude', 'radius_meters', 'toleransi_menit', 'hari_kerja',
    'device_id', 'device_info', 'device_bound_at'
  ];
  const lastCol = Math.max(1, pegawaiSheet.getLastColumn());
  const readCols = Math.max(lastCol, 1);
  const existing = pegawaiSheet.getRange(1, 1, 1, readCols).getValues()[0];
  for (let i = 0; i < expected.length; i++) {
    if (!existing[i] || String(existing[i]).trim() === '') {
      pegawaiSheet.getRange(1, i + 1).setValue(expected[i]);
    }
  }
}

function verifyOrBindEmployeeDevice_(pegawaiSheet, nip, deviceId, deviceInfo, profileFallback, skipLock) {
  const cleanNip = String(nip || '').trim();
  const cleanDevId = String(deviceId || '').trim();
  const cleanDevInfo = String(deviceInfo || 'Perangkat tidak dikenal').trim().slice(0, 120);
  if (!cleanNip || cleanNip === '-' || !cleanDevId) {
    return { ok: true, skipped: true };
  }
  const lock = skipLock ? null : LockService.getScriptLock();
  const gotLock = lock ? lock.tryLock(10000) : false;
  try {
    ensurePegawaiHeaders_(pegawaiSheet);
    const rows = pegawaiSheet.getDataRange().getDisplayValues();
    let targetRow = -1;
    for (let i = 1; i < rows.length; i++) {
      if (String(rows[i][0] || '').trim() === cleanNip) {
        targetRow = i + 1;
        break;
      }
    }
    const tz = Session.getScriptTimeZone() || 'Asia/Makassar';
    const nowStr = Utilities.formatDate(new Date(), tz, 'yyyy-MM-dd HH:mm:ss');
    if (targetRow === -1) {
      const fb = profileFallback || {};
      const nr = pegawaiSheet.getLastRow() + 1;
      pegawaiSheet.getRange(nr, 1).setNumberFormat('@');
      pegawaiSheet.getRange(nr, 5, 1, 2).setNumberFormat('@');
      pegawaiSheet.getRange(nr, 14, 1, 3).setNumberFormat('@');
      pegawaiSheet.getRange(nr, 1, 1, 16).setValues([[
        cleanNip,
        String(fb.nama || 'Pegawai').trim() || 'Pegawai',
        String(fb.jabatan || 'Polisi Pamong Praja').trim() || 'Polisi Pamong Praja',
        String(fb.divisi || 'Satpol PP Prov. Sulteng').trim() || 'Satpol PP Prov. Sulteng',
        '', '', 'YA', '', '', '', '', '', '',
        cleanDevId, cleanDevInfo, nowStr
      ]]);
      return { ok: true, bound: true, created: true, deviceBound: true, deviceInfo: cleanDevInfo, deviceBoundAt: nowStr };
    }
    const rowData = rows[targetRow - 1];
    const boundId = String(rowData[13] || '').trim();
    const boundInfo = String(rowData[14] || '').trim();
    const boundAt = String(rowData[15] || '').trim();
    if (!boundId) {
      pegawaiSheet.getRange(targetRow, 14, 1, 3).setNumberFormat('@');
      pegawaiSheet.getRange(targetRow, 14, 1, 3).setValues([[cleanDevId, cleanDevInfo, nowStr]]);
      return { ok: true, bound: true, deviceBound: true, deviceInfo: cleanDevInfo, deviceBoundAt: nowStr };
    }
    if (boundId === cleanDevId) {
      if (cleanDevInfo && cleanDevInfo !== boundInfo) {
        pegawaiSheet.getRange(targetRow, 15).setNumberFormat('@');
        pegawaiSheet.getRange(targetRow, 15).setValue(cleanDevInfo);
      }
      return { ok: true, bound: false, deviceBound: true, deviceInfo: cleanDevInfo || boundInfo, deviceBoundAt: boundAt };
    }
    const shownDev = boundInfo || 'HP lain';
    return {
      ok: false,
      deviceMismatch: true,
      boundDeviceInfo: shownDev,
      message: 'NIP ini sudah terdaftar di perangkat lain (' + shownDev + '). Hubungi Admin untuk Reset Perangkat di Dashboard.'
    };
  } finally {
    if (gotLock && lock) lock.releaseLock();
  }
}

function resetEmployeeDevice_(pegawaiSheet, nip) {
  const cleanNip = String(nip || '').trim();
  if (!cleanNip) return { ok: false, message: 'NIP pegawai tidak valid.' };
  const lock = LockService.getScriptLock();
  const gotLock = lock ? lock.tryLock(10000) : false;
  try {
    ensurePegawaiHeaders_(pegawaiSheet);
    const rows = pegawaiSheet.getDataRange().getDisplayValues();
    for (let i = 1; i < rows.length; i++) {
      if (String(rows[i][0] || '').trim() === cleanNip) {
        const nama = String(rows[i][1] || cleanNip).trim();
        pegawaiSheet.getRange(i + 1, 14, 1, 3).setValues([['', '', '']]);
        return {
          ok: true,
          message: 'Perangkat untuk ' + nama + ' (NIP ' + cleanNip + ') berhasil direset. Pegawai kini dapat login di perangkat baru.'
        };
      }
    }
    return { ok: false, message: 'Pegawai dengan NIP ' + cleanNip + ' tidak ditemukan.' };
  } finally {
    if (gotLock && lock) lock.releaseLock();
  }
}

function parseCoord_(val) {
  const s = String(val === undefined || val === null ? '' : val).trim().replace(',', '.');
  if (!s) return NaN;
  const n = Number(s);
  return isFinite(n) ? n : NaN;
}

function listEmployees_(pegawaiSheet, globalCfg) {
  ensurePegawaiHeaders_(pegawaiSheet);
  const rows = pegawaiSheet.getDataRange().getDisplayValues();
  const out = [];
  for (let i = 1; i < rows.length; i++) {
    const r = rows[i];
    const nip = String(r[0] || '').trim();
    if (!nip) continue;
    const rawStart = String(r[4] || '').trim();
    const rawEnd = String(r[5] || '').trim();
    const shiftStart = rawStart ? normalizeHhmm_(rawStart, '') : '';
    const shiftEnd = rawEnd ? normalizeHhmm_(rawEnd, '') : '';
    const aktif = String(r[6] || 'YA').trim().toUpperCase() !== 'TIDAK';
    const locName = String(r[7] || '').trim();
    const lat = parseCoord_(r[8]);
    const lng = parseCoord_(r[9]);
    const radRaw = String(r[10] || '').trim();
    const rad = radRaw ? Number(radRaw) : 0;
    const tolRaw = String(r[11] || '').trim();
    const tol = tolRaw !== '' ? Number(tolRaw) : null;
    const workDays = String(r[12] || '').trim();
    const devId = String(r[13] || '').trim();
    const devInfo = String(r[14] || '').trim();
    const devBoundAt = String(r[15] || '').trim();
    const hasCustomLoc = isFinite(lat) && isFinite(lng) && !(lat === 0 && lng === 0);
    const hasCustomShift = Boolean(shiftStart || shiftEnd || tol !== null || workDays);
    out.push({
      nip: nip,
      nama: String(r[1] || 'Pegawai').trim(),
      jabatan: String(r[2] || '-').trim(),
      divisi: String(r[3] || '-').trim(),
      shiftStart: shiftStart,
      shiftEnd: shiftEnd,
      aktif: aktif,
      officeName: locName ? normalizeOfficeName_(locName, '') : '',
      latitude: hasCustomLoc ? lat : null,
      longitude: hasCustomLoc ? lng : null,
      radiusMeters: (isFinite(rad) && rad >= 10) ? Math.round(rad) : null,
      lateToleranceMinutes: (tol !== null && isFinite(tol) && tol >= 0) ? Math.round(tol) : null,
      workDays: workDays,
      hasCustomLocation: hasCustomLoc,
      hasCustomShift: hasCustomShift,
      effectiveOfficeName: locName ? normalizeOfficeName_(locName, globalCfg.officeName) : globalCfg.officeName,
      effectiveRadius: (isFinite(rad) && rad >= 10) ? Math.round(rad) : globalCfg.radiusMeters,
      effectiveShiftStart: shiftStart || globalCfg.workStart,
      effectiveShiftEnd: shiftEnd || globalCfg.workEnd,
      deviceBound: Boolean(devId),
      deviceInfo: devInfo,
      deviceBoundAt: devBoundAt,
      deviceIdShort: devId ? (devId.slice(0, 6) + '...' + devId.slice(-4)) : ''
    });
  }
  out.sort(function (a, b) { return a.nama.localeCompare(b.nama); });
  return out;
}

function listLeaves_(izinSheet) {
  if (!izinSheet) return [];
  const rows = izinSheet.getDataRange().getDisplayValues();
  const out = [];
  for (let i = 1; i < rows.length; i++) {
    const r = rows[i];
    const id = String(r[0] || '').trim();
    const nip = String(r[1] || '').trim();
    if (!id || !nip) continue;
    out.push({
      id: id,
      nip: nip,
      nama: String(r[2] || 'Pegawai').trim(),
      jenis: String(r[3] || 'DINAS_LUAR').trim().toUpperCase(),
      mulai: String(r[4] || '').trim(),
      selesai: String(r[5] || '').trim(),
      keterangan: String(r[6] || '').trim(),
      status: String(r[7] || 'AKTIF').trim().toUpperCase(),
      createdAtIso: String(r[8] || '').trim()
    });
  }
  out.sort(function (a, b) { return String(b.mulai).localeCompare(String(a.mulai)); });
  return out;
}

function getActiveLeaveForDate_(izinSheet, nip, dateStr) {
  if (!izinSheet || !nip) return null;
  const cleanNip = String(nip).trim();
  const d = String(dateStr || '').trim();
  const list = listLeaves_(izinSheet);
  let matched = null;
  for (let i = 0; i < list.length; i++) {
    const l = list[i];
    if (l.status !== 'AKTIF') continue;
    if (l.nip !== cleanNip) continue;
    if (l.mulai && l.selesai && d >= l.mulai && d <= l.selesai) {
      if (l.jenis === 'DINAS_LUAR') return l;
      matched = l;
    }
  }
  return matched;
}

function upsertLeave_(izinSheet, body) {
  const nip = String(body.nip || '').trim();
  const nama = String(body.nama || 'Pegawai').trim();
  const jenis = String(body.jenis || 'DINAS_LUAR').trim().toUpperCase();
  const mulai = String(body.mulai || '').trim();
  const selesai = String(body.selesai || '').trim();
  const keterangan = String(body.keterangan || '').trim();
  const status = String(body.status || 'AKTIF').trim().toUpperCase() === 'BATAL' ? 'BATAL' : 'AKTIF';
  if (!nip) return { ok: false, message: 'NIP pegawai wajib diisi.' };
  if (jenis !== 'CUTI' && jenis !== 'DINAS_LUAR') return { ok: false, message: 'Jenis harus CUTI atau DINAS_LUAR.' };
  if (!mulai || !selesai) return { ok: false, message: 'Tanggal mulai dan selesai wajib diisi.' };
  if (selesai < mulai) return { ok: false, message: 'Tanggal selesai tidak boleh lebih awal dari tanggal mulai.' };

  const rows = izinSheet.getDataRange().getDisplayValues();
  const editId = String(body.id || '').trim();
  const id = editId || Utilities.getUuid();
  let targetRow = -1;
  if (editId) {
    for (let i = 1; i < rows.length; i++) {
      if (String(rows[i][0] || '').trim() === editId) {
        targetRow = i + 1;
        break;
      }
    }
  }
  const isNew = targetRow === -1;
  if (isNew) targetRow = izinSheet.getLastRow() + 1;
  const createdAt = isNew ? new Date().toISOString() : String(rows[targetRow - 1][8] || new Date().toISOString());
  izinSheet.getRange(targetRow, 2).setNumberFormat('@');
  izinSheet.getRange(targetRow, 5, 1, 2).setNumberFormat('@');
  izinSheet.getRange(targetRow, 1, 1, 9).setValues([[id, nip, nama, jenis, mulai, selesai, keterangan, status, createdAt]]);
  return {
    ok: true,
    message: (jenis === 'DINAS_LUAR' ? 'Dinas Luar' : 'Cuti') + ' untuk ' + nama + ' berhasil disimpan.'
  };
}

function deleteLeave_(izinSheet, id) {
  const cleanId = String(id || '').trim();
  if (!cleanId) return { ok: false, message: 'ID tidak valid.' };
  const rows = izinSheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0] || '').trim() === cleanId) {
      izinSheet.deleteRow(i + 1);
      return { ok: true, message: 'Pengaturan cuti/dinas luar berhasil dihapus.' };
    }
  }
  return { ok: false, message: 'Data tidak ditemukan.' };
}

function readWeekendHolidaySetting_(pengaturanSheet) {
  if (!pengaturanSheet) return true;
  const rows = pengaturanSheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0] || '').trim() === 'weekend_holiday') {
      const v = String(rows[i][1] || '').trim().toUpperCase();
      if (v === 'TIDAK' || v === 'FALSE' || v === '0' || v === 'NO' || v === 'OFF') return false;
      return true;
    }
  }
  return true;
}

function saveWeekendHolidaySetting_(pengaturanSheet, enabled) {
  const val = enabled ? 'YA' : 'TIDAK';
  const data = pengaturanSheet.getDataRange().getValues();
  for (let i = 1; i < data.length; i++) {
    if (String(data[i][0] || '').trim() === 'weekend_holiday') {
      pengaturanSheet.getRange(i + 1, 2).setValue(val);
      return;
    }
  }
  const nr = pengaturanSheet.getLastRow() + 1;
  pengaturanSheet.getRange(nr, 1).setValue('weekend_holiday');
  pengaturanSheet.getRange(nr, 2).setValue(val);
}

function listHolidays_(liburSheet) {
  if (!liburSheet) return [];
  const rows = liburSheet.getDataRange().getDisplayValues();
  const out = [];
  for (let i = 1; i < rows.length; i++) {
    const r = rows[i];
    const tanggal = String(r[1] || '').trim().slice(0, 10);
    if (!tanggal) continue;
    const rawJenis = String(r[3] || 'NASIONAL').trim().toUpperCase();
    const jenis = (rawJenis === 'CUTI_BERSAMA' || rawJenis === 'LOKAL') ? rawJenis : 'NASIONAL';
    const rawStatus = String(r[4] || 'AKTIF').trim().toUpperCase();
    const status = (rawStatus === 'NONAKTIF' || rawStatus === 'TIDAK' || rawStatus === 'BATAL') ? 'NONAKTIF' : 'AKTIF';
    out.push({
      id: String(r[0] || ('HOL_' + i)).trim(),
      tanggal: tanggal,
      nama: String(r[2] || 'Hari Libur').trim(),
      jenis: jenis,
      status: status,
      createdAt: String(r[5] || '').trim()
    });
  }
  out.sort(function (a, b) {
    return a.tanggal < b.tanggal ? -1 : (a.tanggal > b.tanggal ? 1 : 0);
  });
  return out;
}

function upsertHoliday_(liburSheet, body) {
  const tanggal = String(body.tanggal || '').trim().slice(0, 10);
  const nama = String(body.nama || '').trim();
  if (tanggal.length !== 10 || !/^\d{4}-\d{2}-\d{2}/.test(tanggal)) {
    return { ok: false, message: 'Tanggal libur harus berformat YYYY-MM-DD.' };
  }
  if (!nama) {
    return { ok: false, message: 'Nama hari libur wajib diisi.' };
  }
  const rawJenis = String(body.jenis || 'NASIONAL').trim().toUpperCase();
  const jenis = (rawJenis === 'CUTI_BERSAMA' || rawJenis === 'LOKAL') ? rawJenis : 'NASIONAL';
  const rawStatus = String(body.status || 'AKTIF').trim().toUpperCase();
  const status = (rawStatus === 'NONAKTIF' || rawStatus === 'TIDAK' || rawStatus === 'BATAL') ? 'NONAKTIF' : 'AKTIF';
  const id = String(body.id || '').trim() || ('HOL-' + tanggal + '-' + Math.floor(Math.random() * 10000));

  const rows = liburSheet.getDataRange().getDisplayValues();
  let targetRow = -1;
  for (let i = 1; i < rows.length; i++) {
    const rId = String(rows[i][0] || '').trim();
    const rDate = String(rows[i][1] || '').trim().slice(0, 10);
    if (body.id && rId === id) { targetRow = i + 1; break; }
    if (!body.id && rDate === tanggal && String(rows[i][2] || '').trim().toLowerCase() === nama.toLowerCase()) {
      targetRow = i + 1;
      break;
    }
  }
  const isNew = targetRow === -1;
  if (isNew) targetRow = liburSheet.getLastRow() + 1;
  const createdAt = isNew ? new Date().toISOString() : String(rows[targetRow - 1][5] || new Date().toISOString());
  liburSheet.getRange(targetRow, 2).setNumberFormat('@');
  liburSheet.getRange(targetRow, 1, 1, 6).setValues([[id, tanggal, nama, jenis, status, createdAt]]);
  return {
    ok: true,
    message: 'Hari libur "' + nama + '" (' + tanggal + ') berhasil disimpan.'
  };
}

function deleteHoliday_(liburSheet, id) {
  const cleanId = String(id || '').trim();
  if (!cleanId) return { ok: false, message: 'ID hari libur tidak valid.' };
  const rows = liburSheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0] || '').trim() === cleanId) {
      liburSheet.deleteRow(i + 1);
      return { ok: true, message: 'Hari libur berhasil dihapus.' };
    }
  }
  return { ok: false, message: 'Data hari libur tidak ditemukan.' };
}

function readSettingValue_(pengaturanSheet, key) {
  if (!pengaturanSheet) return '';
  const data = pengaturanSheet.getDataRange().getValues();
  for (let i = 1; i < data.length; i++) {
    if (String(data[i][0] || '').trim() === key) {
      return String(data[i][1] || '').trim();
    }
  }
  return '';
}

function writeSettingValue_(pengaturanSheet, key, value) {
  if (!pengaturanSheet) return;
  const data = pengaturanSheet.getDataRange().getValues();
  for (let i = 1; i < data.length; i++) {
    if (String(data[i][0] || '').trim() === key) {
      pengaturanSheet.getRange(i + 1, 2).setValue(value);
      return;
    }
  }
  const nr = pengaturanSheet.getLastRow() + 1;
  pengaturanSheet.getRange(nr, 1).setValue(key);
  pengaturanSheet.getRange(nr, 2).setValue(value);
}

function replaceLegacy2026With2027_(liburSheet) {
  const rows = liburSheet.getDataRange().getDisplayValues();
  let removed = 0;
  for (let i = rows.length - 1; i >= 1; i--) {
    const id = String(rows[i][0] || '').trim();
    const tanggal = String(rows[i][1] || '').trim().slice(0, 10);
    const jenis = String(rows[i][3] || 'NASIONAL').trim().toUpperCase();
    const isLegacy2026Seed = tanggal.indexOf('2026-') === 0 && id === ('HOL-' + tanggal) && (jenis === 'NASIONAL' || jenis === 'CUTI_BERSAMA');
    if (isLegacy2026Seed) {
      liburSheet.deleteRow(i + 1);
      removed++;
    }
  }
  const added = seedNationalHolidays2027_(liburSheet);
  return { removed: removed, added: added };
}

function seedNationalHolidays2027_(liburSheet) {
  const existing = listHolidays_(liburSheet);
  const existingDates = {};
  for (let i = 0; i < existing.length; i++) {
    existingDates[existing[i].tanggal] = true;
  }
  let added = 0;
  const nowIso = new Date().toISOString();
  for (let j = 0; j < DEFAULT_HOLIDAYS_2027_.length; j++) {
    const h = DEFAULT_HOLIDAYS_2027_[j];
    if (existingDates[h.tanggal]) continue;
    const nr = liburSheet.getLastRow() + 1;
    liburSheet.getRange(nr, 2).setNumberFormat('@');
    liburSheet.getRange(nr, 1, 1, 6).setValues([[
      'HOL-' + h.tanggal,
      h.tanggal,
      h.nama,
      h.jenis,
      'AKTIF',
      nowIso
    ]]);
    added++;
  }
  return added;
}

function getIsoDayOfWeek_(dateStr) {
  const m = String(dateStr || '').trim().match(/^(\d{4})-(\d{2})-(\d{2})/);
  if (!m) return -1;
  const d = new Date(Date.UTC(Number(m[1]), Number(m[2]) - 1, Number(m[3])));
  return d.getUTCDay();
}

function getHolidayForDate_(liburSheet, pengaturanSheet, dateStr) {
  const target = String(dateStr || '').trim().slice(0, 10);
  const weekendEnabled = readWeekendHolidaySetting_(pengaturanSheet);
  const all = listHolidays_(liburSheet);
  for (let i = 0; i < all.length; i++) {
    const h = all[i];
    if (h.status === 'AKTIF' && h.tanggal === target) {
      return {
        isHoliday: true,
        holidayName: h.nama,
        holidayType: h.jenis,
        isWeekendHoliday: false,
        weekendHolidayEnabled: weekendEnabled,
        greeting: 'Selamat Berlibur'
      };
    }
  }
  if (weekendEnabled) {
    const dow = getIsoDayOfWeek_(target);
    if (dow === 0 || dow === 6) {
      const dayLabel = dow === 6 ? 'Sabtu' : 'Minggu';
      return {
        isHoliday: true,
        holidayName: 'Hari Libur Akhir Pekan (' + dayLabel + ')',
        holidayType: 'AKHIR_PEKAN',
        isWeekendHoliday: true,
        weekendHolidayEnabled: true,
        greeting: 'Selamat Berlibur'
      };
    }
  }
  return {
    isHoliday: false,
    holidayName: '',
    holidayType: '',
    isWeekendHoliday: false,
    weekendHolidayEnabled: weekendEnabled,
    greeting: ''
  };
}

function resolveEmployeeConfig_(pegawaiSheet, pengaturanSheet, nip, dateStr, izinSheet, liburSheet) {
  const base = readOfficeConfig(pengaturanSheet);
  const cleanNip = String(nip || '').trim();
  const targetDate = dateStr || Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
  const activeLibur = liburSheet || null;
  const hol = getHolidayForDate_(activeLibur, pengaturanSheet, targetDate);
  const activeHolidays = listHolidays_(activeLibur).filter(function (h) { return h.status === 'AKTIF'; }).map(function (h) {
    return { id: h.id, tanggal: h.tanggal, nama: h.nama, jenis: h.jenis, status: h.status };
  });
  let result = Object.assign({}, base, {
    isCustomLocation: false,
    isCustomShift: false,
    employeeFound: false,
    employeeNip: cleanNip,
    employeeNama: '',
    employeeJabatan: '',
    employeeDivisi: '',
    assignmentType: 'NORMAL',
    assignmentNote: '',
    assignmentStart: '',
    assignmentEnd: '',
    allowAnyLocation: false,
    isOnLeave: false,
    deviceBound: false,
    deviceInfo: '',
    deviceBoundAt: '',
    isHoliday: Boolean(hol.isHoliday),
    holidayName: String(hol.holidayName || ''),
    holidayType: String(hol.holidayType || ''),
    isWeekendHoliday: Boolean(hol.isWeekendHoliday),
    weekendHolidayEnabled: Boolean(hol.weekendHolidayEnabled),
    holidays: activeHolidays
  });
  if (cleanNip) {
    const emps = listEmployees_(pegawaiSheet, base);
    for (let i = 0; i < emps.length; i++) {
      const e = emps[i];
      if (String(e.nip).trim() === cleanNip) {
        result.employeeFound = true;
        result.employeeNip = String(e.nip).trim();
        result.employeeNama = String(e.nama || '').trim();
        result.employeeJabatan = String(e.jabatan || '').trim();
        result.employeeDivisi = String(e.divisi || '').trim();
        result.officeName = e.hasCustomLocation ? normalizeOfficeName_(e.officeName, 'Pos ' + e.nama) : normalizeOfficeName_(e.officeName, base.officeName);
        result.latitude = e.hasCustomLocation ? e.latitude : base.latitude;
        result.longitude = e.hasCustomLocation ? e.longitude : base.longitude;
        result.radiusMeters = e.radiusMeters ? e.radiusMeters : base.radiusMeters;
        result.workStart = e.shiftStart ? e.shiftStart : base.workStart;
        result.workEnd = e.shiftEnd ? e.shiftEnd : base.workEnd;
        result.lateToleranceMinutes = (e.lateToleranceMinutes !== null) ? e.lateToleranceMinutes : base.lateToleranceMinutes;
        result.workDays = e.workDays ? e.workDays : base.workDays;
        result.isCustomLocation = e.hasCustomLocation;
        result.isCustomShift = e.hasCustomShift;
        result.deviceBound = Boolean(e.deviceBound);
        result.deviceInfo = String(e.deviceInfo || '');
        result.deviceBoundAt = String(e.deviceBoundAt || '');
        break;
      }
    }
    const leave = getActiveLeaveForDate_(izinSheet, cleanNip, targetDate);
    if (leave) {
      result.assignmentType = leave.jenis;
      result.assignmentNote = leave.keterangan || '';
      result.assignmentStart = leave.mulai || '';
      result.assignmentEnd = leave.selesai || '';
      result.allowAnyLocation = (leave.jenis === 'DINAS_LUAR');
      result.isOnLeave = (leave.jenis === 'CUTI');
    }
  }
  return result;
}

function upsertEmployee_(pegawaiSheet, body) {
  ensurePegawaiHeaders_(pegawaiSheet);
  const nip = String(body.nip || '').trim();
  const nama = String(body.nama || '').trim();
  if (!nip) return { ok: false, message: 'NIP pegawai wajib diisi.' };
  if (!nama) return { ok: false, message: 'Nama pegawai wajib diisi.' };
  const jabatan = String(body.jabatan || 'Polisi Pamong Praja').trim();
  const divisi = String(body.divisi || 'Satpol PP Prov. Sulteng').trim();
  const shiftStart = body.shiftStart ? normalizeHhmm_(body.shiftStart, '') : '';
  const shiftEnd = body.shiftEnd ? normalizeHhmm_(body.shiftEnd, '') : '';
  const aktif = (body.aktif === false || String(body.aktif || 'YA').toUpperCase() === 'TIDAK') ? 'TIDAK' : 'YA';
  const officeName = String(body.officeName || '').trim();
  const rawLat = String(body.latitude === undefined || body.latitude === null ? '' : body.latitude).trim();
  const rawLng = String(body.longitude === undefined || body.longitude === null ? '' : body.longitude).trim();
  const latNum = parseCoord_(rawLat);
  const lngNum = parseCoord_(rawLng);
  if ((rawLat !== '' || rawLng !== '') && (!isFinite(latNum) || !isFinite(lngNum) || (latNum === 0 && lngNum === 0))) {
    return { ok: false, message: 'Koordinat latitude/longitude tidak valid. Kosongkan keduanya jika ingin ikut lokasi kantor utama.' };
  }
  const rawRad = String(body.radiusMeters === undefined || body.radiusMeters === null ? '' : body.radiusMeters).trim();
  const radVal = rawRad !== '' ? Math.max(10, Math.min(5000, Math.round(Number(rawRad) || 100))) : '';
  const rawTol = String(body.lateToleranceMinutes === undefined || body.lateToleranceMinutes === null ? '' : body.lateToleranceMinutes).trim();
  const tolVal = rawTol !== '' ? Math.max(0, Math.min(180, Math.round(Number(rawTol) || 0))) : '';
  const workDays = String(body.workDays || '').trim();

  const rowVals = [
    nip, nama, jabatan, divisi, shiftStart, shiftEnd, aktif,
    officeName,
    (rawLat !== '' && rawLng !== '') ? latNum : '',
    (rawLat !== '' && rawLng !== '') ? lngNum : '',
    radVal, tolVal, workDays
  ];

  const rows = pegawaiSheet.getDataRange().getDisplayValues();
  const matchNip = String(body.originalNip || nip).trim();
  let targetRow = -1;
  for (let i = 1; i < rows.length; i++) {
    const rNip = String(rows[i][0] || '').trim();
    if (rNip === matchNip || rNip === nip) {
      targetRow = i + 1;
      break;
    }
  }
  const isNew = targetRow === -1;
  if (isNew) {
    targetRow = pegawaiSheet.getLastRow() + 1;
  }
  pegawaiSheet.getRange(targetRow, 1).setNumberFormat('@');
  pegawaiSheet.getRange(targetRow, 5, 1, 2).setNumberFormat('@');
  // Tulis hanya kolom 1..13 agar binding perangkat (kolom 14..16) tidak terhapus saat edit pegawai.
  pegawaiSheet.getRange(targetRow, 1, 1, rowVals.length).setValues([rowVals]);
  return {
    ok: true,
    message: isNew
      ? ('Pegawai "' + nama + '" berhasil ditambahkan.')
      : ('Data pegawai "' + nama + '" berhasil diperbarui.')
  };
}

function deleteEmployee_(pegawaiSheet, nip) {
  const cleanNip = String(nip || '').trim();
  if (!cleanNip) return { ok: false, message: 'NIP tidak valid.' };
  const rows = pegawaiSheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0] || '').trim() === cleanNip) {
      pegawaiSheet.deleteRow(i + 1);
      return { ok: true, message: 'Data pegawai NIP ' + cleanNip + ' berhasil dihapus.' };
    }
  }
  return { ok: false, message: 'Pegawai dengan NIP ' + cleanNip + ' tidak ditemukan.' };
}

function ensurePegawaiRegistered(pegawaiSheet, body, config) {
  if (!body.nip) return;
  ensurePegawaiHeaders_(pegawaiSheet);
  const rows = pegawaiSheet.getDataRange().getDisplayValues();
  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0] || '').trim() === String(body.nip).trim()) return;
  }
  const nr = pegawaiSheet.getLastRow() + 1;
  pegawaiSheet.getRange(nr, 1).setNumberFormat('@');
  pegawaiSheet.getRange(nr, 5, 1, 2).setNumberFormat('@');
  pegawaiSheet.getRange(nr, 1, 1, 13).setValues([[
    String(body.nip).trim(),
    body.nama || 'Pegawai',
    body.jabatan || 'Polisi Pamong Praja',
    body.divisi || 'Satpol PP Prov. Sulteng',
    '',
    '',
    'YA',
    '',
    '',
    '',
    '',
    '',
    ''
  ]]);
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
  if (cfg && cfg.allowAnyLocation) {
    return { ok: true, lat: la, lng: lo, distance: dist, message: '', dinasLuar: true };
  }
  const maxR = Math.max(10, Number(cfg.radiusMeters || 100));
  if (dist > maxR) {
    const locLabel = cfg.officeName ? (' "' + cfg.officeName + '"') : '';
    return { ok: false, lat: la, lng: lo, distance: dist, message: 'Presensi ditolak! Di luar lokasi tugas' + locLabel + ' (' + Math.round(dist) + 'm, maks ' + maxR + 'm).' };
  }
  return { ok: true, lat: la, lng: lo, distance: dist, message: '' };
}

function computeStatus(tipe, timeStr, workStart, lateToleranceMinutes) {
  if (tipe === 'PULANG') return 'PULANG';
  const hhmm = normalizeHhmm_(timeStr, '00:00');
  const startParts = normalizeHhmm_(workStart, '08:00').split(':');
  const timeParts = hhmm.split(':');
  const startMins = (Number(startParts[0] || 8) * 60) + Number(startParts[1] || 0) + Number(lateToleranceMinutes || 0);
  const checkMins = (Number(timeParts[0] || 0) * 60) + Number(timeParts[1] || 0);
  return (checkMins <= startMins) ? 'TEPAT_WAKTU' : 'TERLAMBAT';
}

function validateSubuhWindow_(timeStr, startHhmm, endHhmm) {
  const s = normalizeHhmm_(startHhmm, '04:30');
  const e = normalizeHhmm_(endHhmm, '06:00');
  const t = normalizeHhmm_(timeStr, '');
  if (!t) return { ok: true };
  const tm = t.split(':');
  const sm = s.split(':');
  const em = e.split(':');
  const tMin = Number(tm[0]) * 60 + Number(tm[1]);
  const sMin = Number(sm[0]) * 60 + Number(sm[1]);
  const eMin = Number(em[0]) * 60 + Number(em[1]);
  if (tMin < sMin || tMin > eMin) {
    return {
      ok: false,
      message: 'Presensi Subuh Berkah hanya dibuka pada pukul ' + s + ' – ' + e + ' WITA.'
    };
  }
  return { ok: true };
}

function readOfficeConfig(pengaturanSheet) {
  const rows = pengaturanSheet.getDataRange().getDisplayValues();
  const map = {};
  for (let i = 1; i < rows.length; i++) {
    map[String(rows[i][0]).trim()] = String(rows[i][1] || '').trim();
  }
  const subuhRaw = String(map['subuh_berkah_enabled'] || 'TIDAK').trim().toUpperCase();
  const subuhOn = (subuhRaw === 'YA' || subuhRaw === 'TRUE' || subuhRaw === '1' || subuhRaw === 'AKTIF');
  return {
    officeName: normalizeOfficeName_(map['office_name'], DEFAULT_OFFICE_NAME),
    latitude: safeNum_(map['office_lat'], -0.897553),
    longitude: safeNum_(map['office_lng'], 119.878073),
    radiusMeters: Math.max(20, Math.round(safeNum_(map['radius_meters'], 100))),
    workStart: normalizeHhmm_(map['work_start'], '08:00'),
    workEnd: normalizeHhmm_(map['work_end'], '16:00'),
    lateToleranceMinutes: Math.max(0, Math.round(safeNum_(map['late_tolerance_minutes'], 15))),
    workDays: map['work_days'] || 'Senin - Jumat',
    subuhBerkahEnabled: subuhOn,
    subuhBerkahStart: normalizeHhmm_(map['subuh_berkah_start'], '04:30'),
    subuhBerkahEnd: normalizeHhmm_(map['subuh_berkah_end'], '06:00'),
    subuhBerkahNote: String(map['subuh_berkah_note'] || 'Sholat Subuh Berjamaah').trim()
  };
}

function saveOfficeConfig(pengaturanSheet, body) {
  const subuhProvided = (body.subuhBerkahEnabled !== undefined && body.subuhBerkahEnabled !== null && body.subuhBerkahEnabled !== '');
  const subuhFlag = subuhProvided
    ? ((body.subuhBerkahEnabled === true || String(body.subuhBerkahEnabled).toUpperCase() === 'YA' || String(body.subuhBerkahEnabled).toUpperCase() === 'TRUE' || String(body.subuhBerkahEnabled).toUpperCase() === 'AKTIF' || String(body.subuhBerkahEnabled) === '1') ? 'YA' : 'TIDAK')
    : '';
  const updates = {
    office_name: body.officeName ? normalizeOfficeName_(body.officeName, DEFAULT_OFFICE_NAME) : '',
    office_lat: body.latitude,
    office_lng: body.longitude,
    radius_meters: body.radiusMeters,
    work_start: body.workStart ? normalizeHhmm_(body.workStart, '08:00') : '',
    work_end: body.workEnd ? normalizeHhmm_(body.workEnd, '16:00') : '',
    late_tolerance_minutes: body.lateToleranceMinutes,
    work_days: body.workDays,
    subuh_berkah_enabled: subuhFlag,
    subuh_berkah_start: body.subuhBerkahStart ? normalizeHhmm_(body.subuhBerkahStart, '04:30') : '',
    subuh_berkah_end: body.subuhBerkahEnd ? normalizeHhmm_(body.subuhBerkahEnd, '06:00') : '',
    subuh_berkah_note: (body.subuhBerkahNote !== undefined && body.subuhBerkahNote !== null) ? String(body.subuhBerkahNote).trim() : undefined
  };
  const data = pengaturanSheet.getDataRange().getValues();
  Object.keys(updates).forEach(function (k) {
    const val = updates[k];
    if (val === undefined || val === null) return;
    if (val === '' && k !== 'subuh_berkah_note') return;
    const isTextTime = (k === 'work_start' || k === 'work_end' || k === 'subuh_berkah_start' || k === 'subuh_berkah_end');
    let found = false;
    for (let i = 1; i < data.length; i++) {
      if (String(data[i][0]).trim() === k) {
        const cell = pengaturanSheet.getRange(i + 1, 2);
        if (isTextTime) cell.setNumberFormat('@');
        cell.setValue(val);
        found = true;
        break;
      }
    }
    if (!found) {
      const nr = pengaturanSheet.getLastRow() + 1;
      pengaturanSheet.getRange(nr, 1).setValue(k);
      const cell = pengaturanSheet.getRange(nr, 2);
      if (isTextTime) cell.setNumberFormat('@');
      cell.setValue(val);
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

    const radStr = String(r[11] || '');
    const inside = radStr === 'DALAM_RADIUS' || radStr === 'DINAS_LUAR';
    const status = String(r[12] || '');
    const divisi = String(r[5] || '');
    const nama = String(r[3] || '');
    const nip = String(r[2] || '');

    if (divisionFilter && divisionFilter !== 'ALL' && divisi !== divisionFilter) continue;
    if (q && nama.toLowerCase().indexOf(q) === -1 && nip.toLowerCase().indexOf(q) === -1) continue;
    if (statusFilter === 'TEPAT_WAKTU' && status !== 'TEPAT_WAKTU') continue;
    if (statusFilter === 'TERLAMBAT' && status !== 'TERLAMBAT') continue;
    if (statusFilter === 'DINAS_LUAR' && status !== 'DINAS_LUAR' && radStr !== 'DINAS_LUAR') continue;
    if (statusFilter === 'SUBUH_BERKAH' && status !== 'SUBUH_BERKAH' && String(r[6]) !== 'SUBUH_BERKAH') continue;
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
      latitude: safeNum_(r[8], 0),
      longitude: safeNum_(r[9], 0),
      distanceMeters: safeNum_(r[10], 0),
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

    const inside = String(r[11]) === 'DALAM_RADIUS' || String(r[11]) === 'DINAS_LUAR';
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
      insideRadius: String(r[11]) === 'DALAM_RADIUS' || String(r[11]) === 'DINAS_LUAR',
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

function normalizeHhmm_(val, fallback) {
  if (val instanceof Date) return Utilities.formatDate(val, Session.getScriptTimeZone(), 'HH:mm');
  const m = String(val || '').match(/\b(\d{1,2})[:.](\d{2})(?::\d{2})?\b/);
  if (!m) return fallback || '08:00';
  const h = Number(m[1]), mn = Number(m[2]);
  if (h < 0 || h > 23 || mn < 0 || mn > 59) return fallback || '08:00';
  return String(h).padStart(2, '0') + ':' + String(mn).padStart(2, '0');
}

function formatTimeCell(val) {
  if (val instanceof Date) {
    return Utilities.formatDate(val, Session.getScriptTimeZone(), 'HH:mm:ss');
  }
  const s = String(val || '');
  const m = s.match(/\b(\d{1,2}:\d{2}(?::\d{2})?)\b/);
  return m ? m[1] : s;
}

/* ============================================================================
 * HALAMAN WEB ADMIN (HTML/CSS/JS TERINTEGRASI)
 * ========================================================================== */

function buildAdminHtml_() {
  const acc = getAdminAccountInfo_();
  const needsSetup = !acc.configured;
  const reqApiSecret = isApiSecretRequired();
  return [
    '<!DOCTYPE html><html lang="id"><head><meta charset="utf-8">',
    '<meta name="viewport" content="width=device-width, initial-scale=1">',
    '<title>B-INTEG • Portal Admin Satpol PP Prov. Sulteng</title>',
    '<link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@500;700&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">',
    '<style>',
    ':root{--navy:#0F315C;--navy-mid:#1B4696;--navy-dark:#081B38;--indigo:#4F5AE8;--indigo-soft:#EEF0FF;--gold:#EAB308;--emerald:#10B981;--emerald-soft:#ECFDF5;--amber:#F59E0B;--amber-soft:#FFFBEB;--red:#EF4444;--red-soft:#FEF2F2;--bg:#F4F6FB;--card:#FFFFFF;--surface:#F8FAFC;--text:#0F172A;--muted:#64748B;--border:#E6ECF4;--shadow:0 6px 24px rgba(15,23,42,.045);--shadow-lg:0 24px 60px rgba(8,27,56,.26);--side-w:258px;}',
    '*{box-sizing:border-box;margin:0;padding:0}',
    'body{font-family:"Plus Jakarta Sans",sans-serif;background:var(--bg);color:var(--text);line-height:1.5;min-height:100vh;-webkit-font-smoothing:antialiased}',
    '.mono{font-family:"JetBrains Mono",monospace}',
    'svg.ico{width:18px;height:18px;flex-shrink:0;display:block}',
    /* LOGIN */
    '.login-screen{min-height:100vh;display:flex;align-items:center;justify-content:center;padding:24px 16px;background:radial-gradient(circle at 85% 15%,rgba(234,179,8,.18),transparent 42%),radial-gradient(circle at 12% 85%,rgba(79,90,232,.26),transparent 45%),linear-gradient(155deg,#1A4B84 0%,var(--navy) 52%,var(--navy-dark) 100%)}',
    '.login-card{width:100%;max-width:420px;background:#fff;border-radius:26px;padding:32px 28px;box-shadow:0 28px 65px rgba(4,16,33,.42);border:1px solid rgba(255,255,255,.3)}',
    '.login-brand{display:flex;align-items:center;gap:12px;margin-bottom:22px}',
    '.login-shield{width:52px;height:52px;border-radius:14px;background:#fff;border:2px solid var(--gold);display:flex;align-items:center;justify-content:center;overflow:hidden;padding:3px;flex-shrink:0;box-shadow:0 8px 18px rgba(15,49,92,.18)}',
    '.login-shield img{width:100%;height:100%;object-fit:contain;display:block}',
    '.login-brand small{display:block;font-size:10.5px;font-weight:700;letter-spacing:.7px;color:var(--muted)}',
    '.login-brand strong{display:block;font-size:21px;font-weight:800;color:var(--navy);line-height:1.15}',
    '.login-brand span{display:block;font-size:10px;font-weight:800;color:#B45309;letter-spacing:.6px;margin-top:2px}',
    '.login-title{font-size:17px;font-weight:800;color:var(--text);margin-bottom:4px}',
    '.login-sub{font-size:12.5px;color:var(--muted);margin-bottom:18px}',
    '.login-err{display:none;background:#FEE2E2;color:#991B1B;border:1px solid #FECACA;border-radius:12px;padding:10px 12px;font-size:12.5px;font-weight:600;margin-bottom:14px}',
    '.login-field{margin-bottom:14px}',
    '.pw-wrap{position:relative}.pw-wrap input{padding-right:66px}',
    '.pw-toggle{position:absolute;right:8px;top:50%;transform:translateY(-50%);border:none;background:transparent;color:var(--navy-mid);font-weight:700;font-size:11.5px;cursor:pointer;padding:6px 8px;border-radius:8px}',
    '.login-footer{margin-top:18px;padding-top:14px;border-top:1px solid var(--border);text-align:center}',
    '.login-footer a{font-size:12.5px;font-weight:700;color:var(--navy-mid);text-decoration:none}',
    '.login-footer a:hover{text-decoration:underline}',
    /* APP SHELL: SIDEBAR + MAIN */
    '#appShell{display:none;min-height:100vh}',
    '.app-layout{display:flex;min-height:100vh}',
    '.sidebar-scrim{display:none;position:fixed;inset:0;background:rgba(8,27,56,.45);backdrop-filter:blur(2px);z-index:35}',
    '.sidebar{width:var(--side-w);background:#fff;border-right:1px solid var(--border);padding:22px 16px;display:flex;flex-direction:column;position:fixed;top:0;left:0;bottom:0;z-index:40;transition:transform .22s ease}',
    '.side-brand{display:flex;align-items:center;gap:12px;padding:2px 6px 20px}',
    '.side-logo{width:44px;height:44px;border-radius:13px;background:#fff;border:1.5px solid var(--gold);display:flex;align-items:center;justify-content:center;overflow:hidden;padding:3px;box-shadow:0 6px 14px rgba(15,49,92,.14);flex-shrink:0}',
    '.side-logo img{width:100%;height:100%;object-fit:contain;display:block}',
    '.side-brand-txt strong{display:block;font-size:16px;font-weight:800;color:var(--navy);letter-spacing:-.2px;line-height:1.15}',
    '.side-brand-txt span{display:block;font-size:10px;font-weight:700;color:#B45309;letter-spacing:.4px;margin-top:2px}',
    '.side-nav{display:flex;flex-direction:column;gap:4px;flex:1;overflow-y:auto}',
    '.nav-item{width:100%;border:none;background:transparent;color:var(--muted);padding:11px 14px;border-radius:13px;font-family:inherit;font-size:13.5px;font-weight:600;display:flex;align-items:center;gap:11px;cursor:pointer;text-align:left;text-decoration:none;transition:all .16s ease}',
    '.nav-item:hover{background:#F1F5F9;color:var(--text)}',
    '.nav-item.active{background:linear-gradient(135deg,#4F5AE8 0%,#2645B8 100%);color:#fff;font-weight:700;box-shadow:0 8px 18px rgba(59,91,219,.28)}',
    '.nav-item.active svg{color:#fff}',
    '.nav-item.danger{color:#DC2626}',
    '.nav-item.danger:hover{background:var(--red-soft)}',
    '.nav-divider{height:1px;background:var(--border);margin:14px 6px 10px}',
    '.nav-section-lbl{font-size:10px;font-weight:800;letter-spacing:.9px;color:#94A3B8;padding:4px 14px 6px;text-transform:uppercase}',
    '.side-profile{margin-top:14px;background:var(--surface);border:1px solid var(--border);border-radius:16px;padding:12px}',
    '.side-prof-row{display:flex;align-items:center;gap:10px;margin-bottom:10px}',
    '.side-avatar{width:38px;height:38px;border-radius:50%;background:var(--indigo-soft);color:var(--indigo);font-weight:800;font-size:15px;display:flex;align-items:center;justify-content:center;flex-shrink:0}',
    '.side-prof-name{font-size:13px;font-weight:800;color:var(--text);line-height:1.2;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}',
    '.side-prof-role{font-size:10px;font-weight:700;color:var(--muted);letter-spacing:.5px;text-transform:uppercase;margin-top:1px}',
    '.side-logout-btn{width:100%;border:1px solid var(--border);background:#fff;color:#475569;padding:8px 12px;border-radius:10px;font-family:inherit;font-size:12.5px;font-weight:700;display:flex;align-items:center;justify-content:center;gap:7px;cursor:pointer;transition:.15s}',
    '.side-logout-btn:hover{border-color:#FECACA;background:var(--red-soft);color:#B91C1C}',
    /* MAIN CONTENT */
    '.main-wrap{flex:1;margin-left:var(--side-w);min-width:0;padding:24px 28px 44px}',
    '.main-inner{max-width:1240px;margin:0 auto}',
    '.page-header{display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:14px;margin-bottom:22px}',
    '.page-hdr-left{display:flex;align-items:center;gap:12px;min-width:0}',
    '.mobile-menu-btn{display:none;width:42px;height:42px;border-radius:12px;border:1px solid var(--border);background:#fff;color:var(--navy);align-items:center;justify-content:center;cursor:pointer;flex-shrink:0}',
    '.page-title{font-size:23px;font-weight:800;color:var(--text);letter-spacing:-.4px;line-height:1.2}',
    '.page-sub{font-size:13px;color:var(--muted);margin-top:2px}',
    '.page-hdr-actions{display:flex;flex-wrap:wrap;align-items:center;gap:10px}',
    '.live-pill{display:inline-flex;align-items:center;gap:8px;background:#fff;border:1px solid var(--border);color:var(--text);padding:8px 14px;border-radius:12px;font-size:12px;font-weight:700;box-shadow:0 2px 8px rgba(15,23,42,.03)}',
    '.dot{width:8px;height:8px;border-radius:50%;background:var(--emerald);box-shadow:0 0 0 3px rgba(16,185,129,.18)}',
    '.panel{display:none}.panel.active{display:block;animation:fadeUp .18s ease}',
    '@keyframes fadeUp{from{opacity:.4;transform:translateY(6px)}to{opacity:1;transform:none}}',
    /* CARDS & KPI */
    '.card{background:var(--card);border:1px solid var(--border);border-radius:20px;padding:22px;margin-bottom:18px;box-shadow:var(--shadow)}',
    '.card-title{font-size:15.5px;font-weight:800;color:var(--text);margin-bottom:14px;display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:10px}',
    '.kpi-grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:16px;margin-bottom:20px}',
    '.kpi-card{background:#fff;border:1px solid var(--border);border-radius:20px;padding:20px;box-shadow:var(--shadow);display:flex;flex-direction:column;justify-content:space-between;min-height:118px;position:relative;overflow:hidden}',
    '.kpi-card.hero{background:linear-gradient(135deg,#1E3A8A 0%,#102554 55%,#091632 100%);border:none;color:#fff;box-shadow:0 14px 28px rgba(15,37,84,.22)}',
    '.kpi-card.hero::after{content:"";position:absolute;right:-26px;top:-26px;width:110px;height:110px;border-radius:50%;background:radial-gradient(circle,rgba(234,179,8,.28),transparent 70%)}',
    '.kpi-top{display:flex;align-items:flex-start;justify-content:space-between;gap:8px}',
    '.kpi-label{font-size:11.5px;font-weight:700;letter-spacing:.4px;color:var(--muted);text-transform:uppercase}',
    '.kpi-card.hero .kpi-label{color:rgba(255,255,255,.78)}',
    '.kpi-ico{width:38px;height:38px;border-radius:50%;display:flex;align-items:center;justify-content:center;flex-shrink:0}',
    '.kpi-ico.indigo{background:var(--indigo-soft);color:var(--indigo)}',
    '.kpi-ico.emerald{background:var(--emerald-soft);color:var(--emerald)}',
    '.kpi-ico.amber{background:var(--amber-soft);color:var(--amber)}',
    '.kpi-ico.red{background:var(--red-soft);color:var(--red)}',
    '.kpi-ico.gold{background:rgba(234,179,8,.2);color:var(--gold)}',
    '.kpi-val{font-size:29px;font-weight:800;margin-top:10px;color:var(--text);letter-spacing:-.5px;line-height:1.1}',
    '.kpi-card.hero .kpi-val{color:#fff}',
    '.kpi-val.c-emerald{color:#059669}.kpi-val.c-amber{color:#D97706}.kpi-val.c-red{color:#DC2626}.kpi-val.c-indigo{color:#3B5BDB}',
    '.kpi-sub{font-size:11.5px;color:var(--muted);margin-top:6px;font-weight:500}',
    '.kpi-card.hero .kpi-sub{color:rgba(255,255,255,.7)}',
    /* ANALYTICS GRID */
    '.charts-grid{display:grid;grid-template-columns:1fr 1.65fr;gap:16px;margin-bottom:20px}',
    '.chart-card{background:#fff;border:1px solid var(--border);border-radius:20px;padding:20px 22px;box-shadow:var(--shadow)}',
    '.chart-head{display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:14px}',
    '.chart-title{font-size:15px;font-weight:800;color:var(--text)}',
    '.chart-legend{display:flex;flex-wrap:wrap;gap:12px;font-size:11.5px;font-weight:600;color:var(--muted)}',
    '.leg-dot{display:inline-block;width:10px;height:10px;border-radius:3px;margin-right:5px;vertical-align:middle}',
    '.donut-wrap{display:flex;align-items:center;justify-content:center;gap:20px;flex-wrap:wrap;padding:6px 0}',
    /* FORMS & BUTTONS */
    '.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:14px}',
    '.grid-2{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:14px}',
    '.grid-3{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:14px}',
    'label.field{display:block;font-size:12px;font-weight:700;color:#475569;margin-bottom:6px}',
    'input,select{width:100%;padding:10.5px 13px;border:1px solid #DCE3EE;border-radius:12px;font-family:inherit;font-size:13.5px;background:#fff;color:var(--text);transition:border-color .15s,box-shadow .15s}',
    'input:focus,select:focus{outline:none;border-color:#4F5AE8;box-shadow:0 0 0 3px rgba(79,90,232,.14)}',
    'input:disabled,select:disabled{background:#F1F5F9;color:#94A3B8;cursor:not-allowed}',
    '.subuh-card{margin-top:16px;border:1px solid #E2E8F0;background:linear-gradient(135deg,#FFFFFF 0%,#FFFDF5 100%)}',
    '.subuh-card.is-on{border-color:#A7F3D0;background:linear-gradient(135deg,#FFFFFF 0%,#F0FDF9 100%)}',
    '.subuh-toggle-row{display:flex;align-items:center;justify-content:space-between;gap:14px;flex-wrap:wrap;padding:14px 16px;border-radius:14px;background:var(--surface);border:1px solid var(--border);margin-bottom:16px}',
    '.subuh-card.is-on .subuh-toggle-row{background:#ECFDF5;border-color:#A7F3D0}',
    '.toggle-wrap{display:inline-flex;align-items:center;gap:10px;cursor:pointer;min-height:48px;padding:0 4px;user-select:none}',
    '.toggle-wrap input{position:absolute;opacity:0;width:0;height:0}',
    '.toggle-track{position:relative;width:50px;height:28px;border-radius:99px;background:#CBD5E1;transition:background .2s;flex-shrink:0}',
    '.toggle-track:before{content:"";position:absolute;left:3px;top:3px;width:22px;height:22px;border-radius:50%;background:#fff;box-shadow:0 2px 5px rgba(15,23,42,.22);transition:transform .2s}',
    '.toggle-wrap input:checked + .toggle-track{background:#10B981}',
    '.toggle-wrap input:checked + .toggle-track:before{transform:translateX(22px)}',
    '.toggle-lbl{font-size:13px;font-weight:800;color:var(--text)}',
    '.search-bar{display:flex;flex-wrap:wrap;gap:10px;align-items:center;justify-content:space-between;margin-bottom:14px}',
    '.search-input-wrap{position:relative;flex:1;min-width:220px;max-width:420px}',
    '.search-input-wrap svg{position:absolute;left:12px;top:50%;transform:translateY(-50%);color:#94A3B8;pointer-events:none}',
    '.search-input-wrap input{padding-left:38px;background:var(--surface)}',
    '.filter-pills{display:flex;flex-wrap:wrap;gap:6px}',
    '.pill-btn{border:1px solid var(--border);background:#fff;color:var(--muted);padding:7px 13px;border-radius:99px;font-family:inherit;font-size:12px;font-weight:700;cursor:pointer;transition:.15s}',
    '.pill-btn.active{background:var(--navy);color:#fff;border-color:var(--navy)}',
    '.btn-row{display:flex;flex-wrap:wrap;gap:10px;margin-top:14px}',
    '.btn{border:none;border-radius:12px;padding:10.5px 16px;font-family:inherit;font-size:13px;font-weight:700;cursor:pointer;display:inline-flex;align-items:center;justify-content:center;gap:8px;transition:all .15s ease;text-decoration:none}',
    '.btn:disabled{opacity:.6;cursor:not-allowed}',
    '.btn-primary{background:linear-gradient(135deg,#3B5BDB 0%,var(--navy) 100%);color:#fff;box-shadow:0 6px 16px rgba(30,58,138,.22)}',
    '.btn-primary:hover{filter:brightness(1.06);transform:translateY(-1px)}',
    '.btn-emerald{background:#fff;color:#059669;border:1px solid #BBF7D0;box-shadow:0 2px 8px rgba(16,185,129,.08)}',
    '.btn-emerald:hover{background:var(--emerald-soft)}',
    '.btn-emerald-solid{background:linear-gradient(135deg,#10B981 0%,#059669 100%);color:#fff;box-shadow:0 6px 14px rgba(16,185,129,.22)}',
    '.btn-outline{background:#fff;color:var(--navy);border:1px solid var(--border)}',
    '.btn-outline:hover{background:var(--surface);border-color:#CBD5E1}',
    '.btn-danger{background:var(--red-soft);color:#B91C1C;border:1px solid #FECACA}',
    '.btn-danger:hover{background:#FEE2E2}',
    '.btn-sm{padding:6.5px 11px;font-size:12px;border-radius:10px}',
    '.btn-ghost{background:transparent;color:var(--muted);padding:7px 10px}',
    '.btn-ghost:hover{background:#F1F5F9;color:var(--text)}',
    /* TOAST */
    '.toast{padding:12px 16px;border-radius:14px;font-size:13px;font-weight:700;margin-bottom:16px;display:none;box-shadow:0 8px 20px rgba(15,23,42,.08)}',
    '.toast.ok{display:block;background:#ECFDF5;color:#065F46;border:1px solid #A7F3D0}',
    '.toast.err{display:block;background:#FEF2F2;color:#991B1B;border:1px solid #FECACA}',
    /* TABLE */
    '.table-wrap{overflow-x:auto}',
    'table{width:100%;border-collapse:separate;border-spacing:0;font-size:13px}',
    'th,td{padding:13px 12px;border-bottom:1px solid #EFF3F8;text-align:left;vertical-align:middle}',
    'th{background:#F8FAFC;color:#64748B;font-weight:700;font-size:11px;text-transform:uppercase;letter-spacing:.5px}',
    'th:first-child{border-radius:12px 0 0 12px}th:last-child{border-radius:0 12px 12px 0}',
    'tbody tr:hover{background:#FAFCFF}',
    'tbody tr:last-child td{border-bottom:none}',
    '.emp-cell{display:flex;align-items:center;gap:11px}',
    '.emp-av{width:38px;height:38px;border-radius:12px;background:var(--indigo-soft);color:var(--indigo);font-weight:800;font-size:13px;display:flex;align-items:center;justify-content:center;flex-shrink:0}',
    '.emp-av.off{background:#F1F5F9;color:#94A3B8}',
    '.badge{display:inline-flex;align-items:center;gap:5px;padding:4px 10px;border-radius:99px;font-size:11px;font-weight:700;white-space:nowrap}',
    '.b-ok{background:#ECFDF5;color:#047857}.b-late{background:#FFFBEB;color:#B45309}.b-out{background:#FEF2F2;color:#B91C1C}.b-navy{background:#EEF2FF;color:#1E40AF}',
    '.selfie-thumb{width:38px;height:38px;border-radius:10px;object-fit:cover;border:1px solid var(--border)}',
    '.empty-state{text-align:center;padding:38px 18px;color:var(--muted)}',
    '.empty-ico{width:54px;height:54px;border-radius:16px;background:var(--indigo-soft);color:var(--indigo);display:inline-flex;align-items:center;justify-content:center;margin-bottom:10px}',
    /* MODAL DIALOG (TAMBAH / EDIT PEGAWAI & CUTI) */
    '.modal-backdrop{position:fixed;inset:0;background:rgba(8,21,48,.58);backdrop-filter:blur(4px);display:none;align-items:center;justify-content:center;padding:18px;z-index:60}',
    '.modal-backdrop.open{display:flex;animation:fadeIn .15s ease}',
    '@keyframes fadeIn{from{opacity:0}to{opacity:1}}',
    '.modal-dialog{background:#fff;border-radius:24px;width:100%;max-width:760px;max-height:92vh;display:flex;flex-direction:column;box-shadow:var(--shadow-lg);border:1px solid #E2E8F0;overflow:hidden;animation:popIn .18s ease}',
    '.modal-dialog.sm{max-width:440px}',
    '@keyframes popIn{from{opacity:.5;transform:scale(.96) translateY(8px)}to{opacity:1;transform:none}}',
    '.modal-header{padding:20px 24px;border-bottom:1px solid var(--border);display:flex;align-items:center;justify-content:space-between;gap:12px;background:#fff}',
    '.modal-hdr-left{display:flex;align-items:center;gap:12px;min-width:0}',
    '.modal-hdr-ico{width:42px;height:42px;border-radius:13px;background:var(--indigo-soft);color:var(--indigo);display:flex;align-items:center;justify-content:center;flex-shrink:0}',
    '.modal-title{font-size:17px;font-weight:800;color:var(--text);line-height:1.2}',
    '.modal-sub{font-size:12px;color:var(--muted);margin-top:2px}',
    '.modal-close{width:36px;height:36px;border-radius:10px;border:1px solid var(--border);background:#fff;color:#64748B;display:flex;align-items:center;justify-content:center;cursor:pointer;font-size:18px;flex-shrink:0}',
    '.modal-close:hover{background:#F1F5F9;color:var(--text)}',
    '.modal-body{padding:20px 24px;overflow-y:auto;flex:1;background:#FAFBFD}',
    '.form-section{background:#fff;border:1px solid var(--border);border-radius:16px;padding:16px 18px;margin-bottom:14px}',
    '.form-section:last-child{margin-bottom:0}',
    '.form-sec-head{display:flex;align-items:center;gap:9px;margin-bottom:12px}',
    '.form-sec-ico{width:28px;height:28px;border-radius:8px;background:#EEF2FF;color:var(--navy-mid);display:flex;align-items:center;justify-content:center;flex-shrink:0}',
    '.form-sec-ico.amber{background:var(--amber-soft);color:#B45309}',
    '.form-sec-ico.emerald{background:var(--emerald-soft);color:#047857}',
    '.form-sec-title{font-size:13.5px;font-weight:800;color:var(--navy)}',
    '.form-sec-hint{font-size:11.5px;color:var(--muted)}',
    '.modal-footer{padding:15px 24px;border-top:1px solid var(--border);background:#fff;display:flex;flex-wrap:wrap;align-items:center;justify-content:flex-end;gap:10px}',
    '.print-header,.print-footer{display:none}',
    /* RESPONSIVE */
    '@media(max-width:1120px){.kpi-grid{grid-template-columns:repeat(2,minmax(0,1fr))}.charts-grid{grid-template-columns:1fr}}',
    '@media(max-width:900px){.sidebar{transform:translateX(-100%)}.sidebar.open{transform:translateX(0);box-shadow:var(--shadow-lg)}.sidebar-scrim.open{display:block}.main-wrap{margin-left:0;padding:16px 14px 36px}.mobile-menu-btn{display:flex}.grid-3{grid-template-columns:repeat(2,minmax(0,1fr))}}',
    '@media(max-width:600px){.kpi-grid{grid-template-columns:1fr 1fr;gap:10px}.kpi-card{padding:15px;min-height:102px}.kpi-val{font-size:23px}.grid-2,.grid-3{grid-template-columns:1fr}.page-title{font-size:19px}.modal-backdrop{padding:10px}.modal-header,.modal-body,.modal-footer{padding:14px 16px}}',
    '@media print{body{background:#fff;color:#000}.login-screen,.sidebar,.sidebar-scrim,.page-header,.no-print,.modal-backdrop,.charts-grid{display:none!important}#appShell{display:block!important}.main-wrap{margin-left:0;padding:0}.panel{display:none!important}#tab-laporan{display:block!important}.card{border:none;box-shadow:none;padding:0}@page{margin:12mm}body{-webkit-print-color-adjust:exact;print-color-adjust:exact}.print-header{display:block;margin-bottom:14px;color:#000}.kop-wrap{display:flex;align-items:center;gap:14px;padding:0 4px 9px;border-bottom:3.5px solid #000}.kop-logo{width:72px;height:auto;display:block;flex-shrink:0}.kop-text{flex:1;text-align:center;font-family:\"Times New Roman\",Times,Georgia,serif;color:#000;line-height:1.24;padding-right:16px}.kop-line-1{font-size:15.5pt;font-weight:400;letter-spacing:.3px;margin:0}.kop-line-2{font-size:19.5pt;font-weight:700;letter-spacing:.4px;margin:1px 0 2px}.kop-line-3{font-size:11pt;font-style:italic;font-weight:400;margin:0}.kop-line-4{font-size:10.5pt;font-weight:400;margin:1px 0 0}.kop-line-4 a{color:#0000FF;text-decoration:underline}.kop-line-5{font-size:10.5pt;font-weight:400;margin:1px 0 0}.print-report-title{text-align:center;font-family:\"Times New Roman\",Times,Georgia,serif;font-size:13pt;font-weight:700;color:#000;letter-spacing:.5px;margin:14px 0 2px}.print-report-meta{text-align:center;font-family:\"Times New Roman\",Times,Georgia,serif;font-size:10pt;color:#222;margin:0 0 8px}.print-footer{display:flex;justify-content:space-between;margin-top:28px;font-size:12px}th{background:#EFEFEF!important;color:#000!important}.selfie-col{display:none!important}.kpi-card{box-shadow:none;border:1px solid #CBD5E1;background:#fff!important;color:#000!important}.kpi-card.hero .kpi-label,.kpi-card.hero .kpi-val,.kpi-card.hero .kpi-sub{color:#000!important}}',
    '</style></head><body>',
    /* LOGIN SCREEN */
    '<div id="loginScreen" class="login-screen"><div class="login-card">',
    '<div class="login-brand"><div class="login-shield"><img src="' + SATPOL_LOGO_DATA_URI_ + '" alt="Logo Satpol PP"></div><div><small>SATPOL PP PROV. SULTENG</small><strong>B-INTEG</strong><span>#BERANI • BERINTEGRITAS</span></div></div>',
    '<div id="loginTitle" class="login-title">Login Dashboard Admin</div>',
    '<div id="loginSub" class="login-sub">Masuk dengan akun administrator untuk mengelola laporan, pegawai, lokasi, dan cuti/dinas luar.</div>',
    '<div id="loginErr" class="login-err"></div>',
    '<form onsubmit="return submitLoginForm(event)">',
    '<div class="login-field"><label class="field">Username Admin</label><input type="text" id="loginUser" autocomplete="username" placeholder="Masukkan username admin" required></div>',
    '<div class="login-field"><label class="field">Password</label><div class="pw-wrap"><input type="password" id="loginPass" autocomplete="current-password" placeholder="Masukkan password" required><button type="button" class="pw-toggle" onclick="togglePw(\'loginPass\',this)">Lihat</button></div></div>',
    '<div class="login-field" id="loginConfirmWrap" style="display:none"><label class="field">Konfirmasi Password</label><div class="pw-wrap"><input type="password" id="loginPassConfirm" autocomplete="new-password" placeholder="Ulangi password baru"><button type="button" class="pw-toggle" onclick="togglePw(\'loginPassConfirm\',this)">Lihat</button></div></div>',
    '<div class="login-field" id="loginSecretWrap" style="display:none"><label class="field">API Secret</label><input type="password" id="loginApiSecret" placeholder="Masukkan API_SECRET Apps Script"></div>',
    '<button type="submit" class="btn btn-primary" id="loginSubmitBtn" style="width:100%;padding:13px;margin-top:6px;font-size:14px">Masuk Dashboard</button>',
    '</form>',
    '<div class="login-footer"><a href="?page=pegawai" target="_top">Buka Mode Presensi Pegawai (Login NIP) &rarr;</a></div>',
    '</div></div>',
    /* APP SHELL */
    '<div id="appShell"><div class="app-layout">',
    '<div id="sidebarScrim" class="sidebar-scrim" onclick="toggleSidebar(false)"></div>',
    /* SIDEBAR */
    '<aside id="sidebar" class="sidebar no-print">',
    '<div class="side-brand">',
    '<div class="side-logo"><img src="' + SATPOL_LOGO_DATA_URI_ + '" alt="Logo Satpol PP"></div>',
    '<div class="side-brand-txt"><strong>B-INTEG</strong><span>#BERANI • BERINTEGRITAS</span></div>',
    '</div>',
    '<nav class="side-nav">',
    '<button class="nav-item active" data-tab="laporan" onclick="switchTab(\'laporan\',this)"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/></svg>Dashboard &amp; Laporan</button>',
    '<button class="nav-item" data-tab="pegawai" onclick="switchTab(\'pegawai\',this)"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>Data Pegawai</button>',
    '<button class="nav-item" data-tab="perangkat" onclick="switchTab(\'perangkat\',this)"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="5" y="2" width="14" height="20" rx="2"/><line x1="12" y1="18" x2="12.01" y2="18"/></svg>Perangkat &amp; Reset</button>',
    '<button class="nav-item" data-tab="izin" onclick="switchTab(\'izin\',this)"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>Cuti &amp; Dinas Luar</button>',
    '<button class="nav-item" data-tab="libur" onclick="switchTab(\'libur\',this)"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/><path d="M9 16l2 2 4-4"/></svg>Hari Libur</button>',
    '<button class="nav-item" data-tab="waktu" onclick="switchTab(\'waktu\',this)"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><polyline points="12 7 12 12 15 15"/></svg>Atur Waktu Absensi</button>',
    '<button class="nav-item" data-tab="lokasi" onclick="switchTab(\'lokasi\',this)"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>Lokasi Geofence</button>',
    '<div class="nav-divider"></div>',
    '<div class="nav-section-lbl">Administrator Panel</div>',
    '<button class="nav-item" onclick="openAccountModal()"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9"/><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"/></svg>Ubah Akun Admin</button>',
    '<a class="nav-item" href="?page=pegawai" target="_top"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="5" y="2" width="14" height="20" rx="2"/><line x1="12" y1="18" x2="12.01" y2="18"/></svg>Mode Presensi Pegawai</a>',
    '</nav>',
    '<div class="side-profile">',
    '<div class="side-prof-row"><div class="side-avatar" id="sideAvatar">A</div><div style="min-width:0"><div class="side-prof-name" id="adminUserBadge">Admin</div><div class="side-prof-role">Administrator</div></div></div>',
    '<button class="side-logout-btn" onclick="logoutAdmin()"><svg class="ico" style="width:15px;height:15px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>Keluar</button>',
    '</div>',
    '</aside>',
    /* MAIN CONTENT */
    '<main class="main-wrap"><div class="main-inner">',
    '<div class="page-header no-print">',
    '<div class="page-hdr-left">',
    '<button class="mobile-menu-btn" onclick="toggleSidebar(true)" aria-label="Menu"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/></svg></button>',
    '<div><h1 class="page-title" id="pageTitle">Overview Presensi</h1><p class="page-sub" id="ssName">Satpol PP Prov. Sulawesi Tengah • Memuat database...</p></div>',
    '</div>',
    '<div class="page-hdr-actions" id="pageActions">',
    '<div class="live-pill"><span class="dot"></span><span id="officeBadge">Google Sheets Aktif</span></div>',
    '<button class="btn btn-emerald" id="hdrExportBtn" onclick="exportCsv()"><svg class="ico" style="width:16px;height:16px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>Excel / CSV</button>',
    '<button class="btn btn-primary" id="hdrAddEmpBtn" style="display:none" onclick="openEmpModal()"><svg class="ico" style="width:16px;height:16px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>Tambah Data Pegawai</button>',
    '<button class="btn btn-primary" id="hdrAddLeaveBtn" style="display:none" onclick="openLeaveModal()"><svg class="ico" style="width:16px;height:16px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>Tambah Cuti / DL</button>',
    '<button class="btn btn-primary" id="hdrAddHolidayBtn" style="display:none" onclick="openHolidayModal()"><svg class="ico" style="width:16px;height:16px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>Tambah Hari Libur</button>',
    '</div></div>',
    '<div id="toast" class="toast no-print"></div>',
    /* TAB 1: DASHBOARD & LAPORAN */
    '<div id="tab-laporan" class="panel active">',
    '<div class="print-header"><div class="kop-wrap"><img class="kop-logo" src="data:image/png;base64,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" alt="Lambang Provinsi Sulawesi Tengah"><div class="kop-text"><p class="kop-line-1">PEMERINTAH PROVINSI SULAWESI TENGAH</p><p class="kop-line-2">SATUAN POLISI PAMONG PRAJA</p><p class="kop-line-3">Jl. Pramuka No. 21 &nbsp;Telp. (0451) 421210 PALU &ndash; 94111</p><p class="kop-line-4">Email: <a href="mailto:satpolpp.provsulteng@gmail.com">satpolpp.provsulteng@gmail.com</a></p><p class="kop-line-5">www.satpolpp.sultengprov.go.id</p></div></div><h2 id="printTitle" class="print-report-title">LAPORAN KEHADIRAN PEGAWAI</h2><p id="printMeta" class="print-report-meta"></p></div>',
    '<div class="kpi-grid">',
    '<div class="kpi-card hero"><div class="kpi-top"><div class="kpi-label">Total Catatan</div><div class="kpi-ico gold"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg></div></div><div class="kpi-val" id="kTotal">0</div><div class="kpi-sub">Total presensi terfilter</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Tepat Waktu</div><div class="kpi-ico emerald"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg></div></div><div class="kpi-val c-emerald" id="kOnTime">0</div><div class="kpi-sub">Hadir sesuai jadwal</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Terlambat</div><div class="kpi-ico amber"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg></div></div><div class="kpi-val c-amber" id="kLate">0</div><div class="kpi-sub">Melewati batas toleransi</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Luar Radius GPS</div><div class="kpi-ico red"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg></div></div><div class="kpi-val c-red" id="kOut">0</div><div class="kpi-sub">Perlu verifikasi lokasi</div></div>',
    '</div>',
    '<div class="charts-grid no-print">',
    '<div class="chart-card"><div class="chart-head"><span class="chart-title">Distribusi Kehadiran</span></div><div id="distChartWrap" class="donut-wrap"><div style="color:var(--muted);font-size:12.5px;padding:24px 0">Menunggu data laporan...</div></div></div>',
    '<div class="chart-card"><div class="chart-head"><span class="chart-title">Tren Presensi Terfilter</span><div class="chart-legend"><span><i class="leg-dot" style="background:#10B981"></i>Tepat Waktu</span><span><i class="leg-dot" style="background:#F59E0B"></i>Terlambat</span><span><i class="leg-dot" style="background:#4F5AE8"></i>Lainnya</span></div></div><div id="trendChartWrap" style="width:100%;min-height:175px;display:flex;align-items:center;justify-content:center;color:var(--muted);font-size:12.5px">Menunggu data laporan...</div></div>',
    '</div>',
    '<div class="card no-print"><div class="card-title"><span>Filter Laporan Kehadiran Pegawai</span><button class="btn btn-outline btn-sm" onclick="loadReport()">Muat Ulang</button></div>',
    '<div class="grid"><div><label class="field">Dari Tanggal</label><input type="date" id="fStart"></div><div><label class="field">Sampai Tanggal</label><input type="date" id="fEnd"></div><div><label class="field">Bidang / Unit</label><select id="fDiv"><option value="ALL">Semua Unit</option></select></div><div><label class="field">Status</label><select id="fStatus"><option value="ALL">Semua Status</option><option value="TEPAT_WAKTU">Tepat Waktu</option><option value="TERLAMBAT">Terlambat</option><option value="SUBUH_BERKAH">Subuh Berkah</option><option value="DINAS_LUAR">Dinas Luar</option><option value="PULANG">Check-Out Pulang</option><option value="LUAR_RADIUS">Di Luar Radius GPS</option></select></div><div><label class="field">Cari Nama / NIP Pegawai</label><input type="text" id="fSearch" placeholder="Ketik nama atau NIP..."></div></div>',
    '<div class="btn-row"><button class="btn btn-primary" onclick="loadReport()">Tampilkan Laporan</button><button class="btn btn-emerald-solid" onclick="printReport()">Cetak Laporan (Print / PDF)</button><button class="btn btn-outline" onclick="exportCsv()">Ekspor CSV</button></div></div>',
    '<div class="card"><div class="card-title no-print"><span>Data Kehadiran Pegawai</span><span class="badge b-navy mono" id="reportCountLabel">0 baris</span></div>',
    '<div class="table-wrap"><table><thead><tr><th>Tanggal</th><th>NIP</th><th>Nama Pegawai &amp; Unit</th><th>Tipe</th><th>Waktu</th><th>Lokasi GPS &amp; Jarak</th><th>Status</th><th class="selfie-col">Selfie</th><th>Catatan</th></tr></thead><tbody id="reportBody"><tr><td colspan="9" style="text-align:center;padding:24px;color:var(--muted)">Memuat data...</td></tr></tbody></table></div></div>',
    '<div class="print-footer"><div>Dicetak melalui Portal Web Admin Satpol PP Prov. Sulteng</div><div style="text-align:center">Mengetahui,<br>Kasubbag Kepegawaian / Admin<br><br><br>( ____________________ )</div></div></div>',
    /* TAB 2: DATA PEGAWAI (FORM MUNCUL SEBAGAI MODAL) */
    '<div id="tab-pegawai" class="panel">',
    '<div class="kpi-grid">',
    '<div class="kpi-card hero"><div class="kpi-top"><div class="kpi-label">Total Pegawai</div><div class="kpi-ico gold"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg></div></div><div class="kpi-val" id="ekTotal">0</div><div class="kpi-sub">Terdaftar di database</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Pegawai Aktif</div><div class="kpi-ico emerald"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><polyline points="16 11 18 13 22 9"/></svg></div></div><div class="kpi-val c-emerald" id="ekActive">0</div><div class="kpi-sub">Dapat melakukan presensi</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Pos Jaga Khusus</div><div class="kpi-ico indigo"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg></div></div><div class="kpi-val c-indigo" id="ekCustomLoc">0</div><div class="kpi-sub">Koordinat di luar kantor utama</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Jam Shift Khusus</div><div class="kpi-ico amber"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><circle cx="12" cy="12" r="9"/><polyline points="12 7 12 12 15 15"/></svg></div></div><div class="kpi-val c-amber" id="ekCustomShift">0</div><div class="kpi-sub">Jadwal jam dinas berbeda</div></div>',
    '</div>',
    '<div class="card"><div class="card-title"><span>Daftar Pegawai &amp; Penugasan Pos</span><div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap"><span class="badge b-navy mono" id="empCountLabel">0 pegawai</span><button class="btn btn-outline btn-sm" onclick="loadEmployees()">Muat Ulang</button><button class="btn btn-primary btn-sm" onclick="openEmpModal()"><svg class="ico" style="width:14px;height:14px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>Tambah Data Pegawai</button></div></div>',
    '<div class="search-bar"><div class="search-input-wrap"><svg class="ico" style="width:16px;height:16px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg><input type="text" id="empSearch" placeholder="Cari nama, NIP, unit, atau nama pos jaga..." oninput="renderEmployees()"></div>',
    '<div class="filter-pills" id="empFilterPills"><button class="pill-btn active" onclick="setEmpFilter(\'ALL\',this)">Semua</button><button class="pill-btn" onclick="setEmpFilter(\'AKTIF\',this)">Aktif</button><button class="pill-btn" onclick="setEmpFilter(\'LOC\',this)">Lokasi Khusus</button><button class="pill-btn" onclick="setEmpFilter(\'SHIFT\',this)">Jam Khusus</button></div></div>',
    '<div class="table-wrap"><table><thead><tr><th>Pegawai &amp; NIP</th><th>Jam Dinas</th><th>Lokasi Absen / Pos</th><th>Perangkat (HP)</th><th>Status</th><th style="text-align:right">Aksi</th></tr></thead><tbody id="empBody"><tr><td colspan="6" style="text-align:center;padding:28px;color:var(--muted)">Memuat data pegawai...</td></tr></tbody></table></div></div></div>',
    /* TAB 2B: PERANGKAT & RESET (1 NIP = 1 HP) */
    '<div id="tab-perangkat" class="panel">',
    '<div class="kpi-grid">',
    '<div class="kpi-card hero"><div class="kpi-top"><div class="kpi-label">Total Pegawai</div><div class="kpi-ico gold"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="5" y="2" width="14" height="20" rx="2"/><line x1="12" y1="18" x2="12.01" y2="18"/></svg></div></div><div class="kpi-val" id="dkTotal">0</div><div class="kpi-sub">Aturan 1 NIP = 1 perangkat</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Perangkat Terikat</div><div class="kpi-ico emerald"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg></div></div><div class="kpi-val c-emerald" id="dkBound">0</div><div class="kpi-sub">Sudah login &amp; terkunci</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Belum Login</div><div class="kpi-ico amber"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg></div></div><div class="kpi-val c-amber" id="dkUnbound">0</div><div class="kpi-sub">Siap daftar HP baru</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Kebijakan Login</div><div class="kpi-ico indigo"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg></div></div><div class="kpi-val c-indigo" style="font-size:21px">1 NIP / 1 HP</div><div class="kpi-sub">Reset hanya oleh Admin</div></div>',
    '</div>',
    '<div class="card"><div class="card-title"><span>Manajemen Perangkat Pegawai &amp; Reset HP</span><div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap"><span class="badge b-navy mono" id="devCountLabel">0 pegawai</span><button class="btn btn-outline btn-sm" onclick="loadEmployees()">Muat Ulang</button></div></div>',
    '<p style="font-size:12.5px;color:var(--muted);margin-bottom:14px">Setiap NIP hanya dapat login pada 1 perangkat (HP). Jika pegawai ganti HP atau tidak bisa login, klik <b>Reset Perangkat</b> agar pegawai dapat login di perangkat baru.</p>',
    '<div class="search-bar"><div class="search-input-wrap"><svg class="ico" style="width:16px;height:16px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg><input type="text" id="devSearch" placeholder="Cari nama, NIP, atau jenis HP..." oninput="renderDevices()"></div>',
    '<div class="filter-pills" id="devFilterPills"><button class="pill-btn active" onclick="setDevFilter(\'ALL\',this)">Semua</button><button class="pill-btn" onclick="setDevFilter(\'BOUND\',this)">Terikat</button><button class="pill-btn" onclick="setDevFilter(\'UNBOUND\',this)">Belum Terikat</button></div></div>',
    '<div class="table-wrap"><table><thead><tr><th>Pegawai &amp; NIP</th><th>Status Perangkat</th><th>Informasi Perangkat (HP)</th><th>Waktu Terdaftar</th><th style="text-align:right">Aksi</th></tr></thead><tbody id="devBody"><tr><td colspan="5" style="text-align:center;padding:28px;color:var(--muted)">Memuat data perangkat...</td></tr></tbody></table></div></div></div>',
    /* TAB 3: CUTI & DINAS LUAR */
    '<div id="tab-izin" class="panel">',
    '<div class="kpi-grid">',
    '<div class="kpi-card hero"><div class="kpi-top"><div class="kpi-label">Total Pengajuan</div><div class="kpi-ico gold"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg></div></div><div class="kpi-val" id="lkTotal">0</div><div class="kpi-sub">Semua catatan izin</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Aktif Hari Ini</div><div class="kpi-ico emerald"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg></div></div><div class="kpi-val c-emerald" id="lkToday">0</div><div class="kpi-sub">Berlaku tanggal hari ini</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Dinas Luar</div><div class="kpi-ico indigo"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg></div></div><div class="kpi-val c-indigo" id="lkDL">0</div><div class="kpi-sub">Bebas lokasi absen GPS</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Cuti</div><div class="kpi-ico amber"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/></svg></div></div><div class="kpi-val c-amber" id="lkCuti">0</div><div class="kpi-sub">Tidak perlu presensi</div></div>',
    '</div>',
    '<div class="card"><div class="card-title"><span>Daftar Cuti &amp; Dinas Luar Pegawai</span><div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap"><span class="badge b-navy mono" id="lvCountLabel">0 data</span><button class="btn btn-outline btn-sm" onclick="loadLeaves()">Muat Ulang</button><button class="btn btn-primary btn-sm" onclick="openLeaveModal()"><svg class="ico" style="width:14px;height:14px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>Tambah Cuti / DL</button></div></div>',
    '<div class="search-bar"><div class="search-input-wrap"><svg class="ico" style="width:16px;height:16px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg><input type="text" id="lvSearch" placeholder="Cari nama, NIP, atau keterangan..." oninput="renderLeaves()"></div>',
    '<select id="lvFilterJenis" style="max-width:190px;background:var(--surface)" onchange="renderLeaves()"><option value="ALL">Semua Jenis</option><option value="DINAS_LUAR">Dinas Luar</option><option value="CUTI">Cuti</option></select></div>',
    '<div class="table-wrap"><table><thead><tr><th>Pegawai</th><th>Jenis</th><th>Periode</th><th>Keterangan</th><th>Status</th><th style="text-align:right">Aksi</th></tr></thead><tbody id="lvBody"><tr><td colspan="6" style="text-align:center;padding:28px;color:var(--muted)">Memuat data cuti &amp; dinas luar...</td></tr></tbody></table></div></div></div>',
    /* TAB 3B: HARI LIBUR NASIONAL & AKHIR PEKAN */
    '<div id="tab-libur" class="panel">',
    '<div class="kpi-grid">',
    '<div class="kpi-card hero"><div class="kpi-top"><div class="kpi-label">Total Hari Libur</div><div class="kpi-ico gold"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg></div></div><div class="kpi-val" id="hkTotal">0</div><div class="kpi-sub">Terjadwal di database</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Libur Nasional</div><div class="kpi-ico emerald"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg></div></div><div class="kpi-val c-emerald" id="hkNas">0</div><div class="kpi-sub">Tanggal merah nasional</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Cuti Bersama / Lokal</div><div class="kpi-ico indigo"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/></svg></div></div><div class="kpi-val c-indigo" id="hkOther">0</div><div class="kpi-sub">Cuti bersama &amp; libur daerah</div></div>',
    '<div class="kpi-card"><div class="kpi-top"><div class="kpi-label">Akhir Pekan</div><div class="kpi-ico amber"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3"><circle cx="12" cy="12" r="5"/></svg></div></div><div class="kpi-val c-amber" id="hkWeekend" style="font-size:20px">Libur</div><div class="kpi-sub">Sabtu &amp; Minggu otomatis</div></div>',
    '</div>',
    '<div class="card" style="margin-bottom:16px"><div class="card-title"><span>Pengaturan Hari Libur Akhir Pekan (Sabtu &amp; Minggu)</span><button class="btn btn-outline btn-sm" onclick="seedNationalHolidays()">Muat Libur Nasional 2027</button></div>',
    '<div style="display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:12px"><div style="font-size:12.5px;color:var(--muted);max-width:560px">Saat aktif, aplikasi pegawai otomatis menampilkan <b>"Selamat Berlibur"</b> setiap hari Sabtu, Minggu, serta pada tanggal libur nasional/cuti bersama/lokal yang aktif di bawah ini.</div><div style="display:flex;align-items:center;gap:8px"><select id="cfgWeekendHoliday" style="min-width:190px"><option value="YA">Sabtu &amp; Minggu = Libur</option><option value="TIDAK">Sabtu &amp; Minggu = Masuk</option></select><button class="btn btn-primary btn-sm" onclick="saveWeekendHoliday()">Simpan</button></div></div></div>',
    '<div class="card"><div class="card-title"><span>Daftar Hari Libur Nasional, Cuti Bersama &amp; Lokal</span><div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap"><span class="badge b-navy mono" id="holCountLabel">0 hari</span><button class="btn btn-outline btn-sm" onclick="loadHolidays()">Muat Ulang</button><button class="btn btn-primary btn-sm" onclick="openHolidayModal()">+ Tambah Hari Libur</button></div></div>',
    '<div class="search-bar"><div class="search-input-wrap"><svg class="ico" style="width:16px;height:16px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg><input type="text" id="holSearch" placeholder="Cari tanggal atau nama hari libur..." oninput="renderHolidays()"></div>',
    '<div class="filter-pills" id="holFilterPills"><button class="pill-btn active" onclick="setHolFilter(\'ALL\',this)">Semua</button><button class="pill-btn" onclick="setHolFilter(\'NASIONAL\',this)">Nasional</button><button class="pill-btn" onclick="setHolFilter(\'CUTI_BERSAMA\',this)">Cuti Bersama</button><button class="pill-btn" onclick="setHolFilter(\'LOKAL\',this)">Lokal</button></div></div>',
    '<div class="table-wrap"><table><thead><tr><th>Tanggal</th><th>Nama Hari Libur</th><th>Jenis</th><th>Status</th><th style="text-align:right">Aksi</th></tr></thead><tbody id="holBody"><tr><td colspan="5" style="text-align:center;padding:28px;color:var(--muted)">Memuat data hari libur...</td></tr></tbody></table></div></div></div>',
    /* TAB 4: WAKTU ABSENSI */
    '<div id="tab-waktu" class="panel"><div class="card"><div class="card-title"><span>Pengaturan Jam Kerja &amp; Toleransi Keterlambatan (Default Kantor)</span></div>',
    '<p style="font-size:12.5px;color:var(--muted);margin-bottom:16px">Jadwal ini berlaku otomatis bagi seluruh pegawai kecuali pegawai yang memiliki jam shift khusus di menu Data Pegawai.</p>',
    '<div class="grid-2"><div><label class="field">Jam Masuk Kerja</label><input type="time" id="cfgWorkStart" value="08:00"></div><div><label class="field">Jam Pulang Kerja</label><input type="time" id="cfgWorkEnd" value="16:00"></div><div><label class="field">Toleransi Terlambat (Menit)</label><input type="number" id="cfgTolerance" min="0" max="120" value="15"></div><div><label class="field">Hari Kerja Aktif</label><select id="cfgWorkDays"><option value="Senin - Jumat">Senin - Jumat (5 Hari)</option><option value="Senin - Sabtu">Senin - Sabtu (6 Hari)</option><option value="Shift Harian">Setiap Hari (Shift)</option></select></div></div>',
    '<div class="btn-row" style="margin-top:20px"><button class="btn btn-primary" onclick="saveSettings()">Simpan Pengaturan Waktu ke Sheets</button></div></div>',
    '<div class="card subuh-card" id="subuhCard"><div class="card-title"><span style="display:inline-flex;align-items:center;gap:8px"><svg class="ico" style="color:#D97706" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>Program Absen &ldquo;Subuh Berkah&rdquo;</span><span class="badge b-out" id="subuhStatusBadge">NONAKTIF</span></div>',
    '<p style="font-size:12.5px;color:var(--muted);margin-bottom:14px">Aktifkan sesi presensi khusus pagi hari bagi pegawai Satpol PP Prov. Sulteng yang mengikuti kegiatan Subuh Berkah.</p>',
    '<div class="subuh-toggle-row"><div><div style="font-size:13.5px;font-weight:800;color:var(--text)">Status Absen Subuh Berkah</div><div id="subuhHintText" style="font-size:12px;color:var(--muted);margin-top:2px">Saat ini nonaktif. Geser sakelar untuk mengaktifkan.</div></div><label class="toggle-wrap" for="cfgSubuhEnabled"><input type="checkbox" id="cfgSubuhEnabled" onchange="onToggleSubuhBerkah()"><span class="toggle-track"></span><span class="toggle-lbl" id="subuhToggleLbl">Nonaktif</span></label></div>',
    '<div class="grid-3"><div><label class="field">Jam Mulai Subuh Berkah</label><input type="time" id="cfgSubuhStart" value="04:30"></div><div><label class="field">Jam Selesai Subuh Berkah</label><input type="time" id="cfgSubuhEnd" value="06:00"></div><div><label class="field">Keterangan Kegiatan</label><input type="text" id="cfgSubuhNote" placeholder="Sholat Subuh Berjamaah"></div></div>',
    '<div class="btn-row" style="margin-top:18px"><button class="btn btn-emerald-solid" onclick="saveSettings()">Simpan Pengaturan Subuh Berkah</button></div></div></div>',
    /* TAB 5: LOKASI GEOFENCE */
    '<div id="tab-lokasi" class="panel"><div class="card"><div class="card-title"><span>Pengaturan Titik Geofence &amp; Radius Kantor Utama</span></div>',
    '<p style="font-size:12.5px;color:var(--muted);margin-bottom:16px">Pegawai hanya dapat melakukan presensi di dalam radius titik ini (kecuali pos khusus atau status Dinas Luar).</p>',
    '<div class="grid-2"><div><label class="field">Nama Lokasi / Kantor</label><input type="text" id="cfgOfficeName" placeholder="Kantor Satpol PP Prov. Sulteng"></div><div><label class="field">Radius Toleransi (Meter)</label><input type="number" id="cfgRadius" min="20" max="5000" value="100"></div><div><label class="field">Latitude</label><input type="number" step="0.000001" id="cfgLat"></div><div><label class="field">Longitude</label><input type="number" step="0.000001" id="cfgLng"></div></div>',
    '<div class="btn-row" style="margin-top:20px"><button class="btn btn-outline" onclick="useBrowserGps()">Gunakan Lokasi GPS Browser Saat Ini</button><button class="btn btn-outline" onclick="openGoogleMapsPreview()">Buka Titik di Google Maps</button><button class="btn btn-emerald-solid" onclick="saveSettings()">Simpan Lokasi ke Google Sheets</button></div></div></div>',
    '</div></main></div></div>',
    /* MODAL: TAMBAH / EDIT DATA PEGAWAI */
    '<div id="empModal" class="modal-backdrop" onclick="if(event.target===this)closeEmpModal()"><div class="modal-dialog">',
    '<div class="modal-header"><div class="modal-hdr-left"><div class="modal-hdr-ico"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><line x1="19" y1="8" x2="19" y2="14"/><line x1="22" y1="11" x2="16" y2="11"/></svg></div><div><div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap"><h3 class="modal-title" id="empFormTitle">Tambah Data Pegawai</h3><span class="badge b-navy" id="empEditBadge" style="display:none">Mode Edit</span></div><p class="modal-sub">Atur identitas, jadwal shift khusus, dan titik pos jaga pegawai.</p></div></div><button class="modal-close" onclick="closeEmpModal()" aria-label="Tutup">&times;</button></div>',
    '<div class="modal-body"><input type="hidden" id="empOrigNip">',
    '<div class="form-section"><div class="form-sec-head"><div class="form-sec-ico"><svg class="ico" style="width:15px;height:15px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg></div><div><div class="form-sec-title">Identitas Pegawai</div><div class="form-sec-hint">Kolom bertanda (*) wajib diisi.</div></div></div>',
    '<div class="grid-2">',
    '<div><label class="field">NIP Pegawai *</label><input type="text" id="empNip" placeholder="Contoh: 198501012010011001"></div>',
    '<div><label class="field">Nama Lengkap *</label><input type="text" id="empNama" placeholder="Nama lengkap pegawai"></div>',
    '<div><label class="field">Jabatan</label><input type="text" id="empJabatan" placeholder="Polisi Pamong Praja"></div>',
    '<div><label class="field">Bidang / Unit / Pos Jaga</label><input type="text" id="empDivisi" placeholder="Contoh: Pos Kantor Gubernur"></div>',
    '<div><label class="field">Status Pegawai</label><select id="empAktif"><option value="YA">Aktif</option><option value="TIDAK">Nonaktif</option></select></div>',
    '</div></div>',
    '<div class="form-section"><div class="form-sec-head"><div class="form-sec-ico amber"><svg class="ico" style="width:15px;height:15px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><circle cx="12" cy="12" r="9"/><polyline points="12 7 12 12 15 15"/></svg></div><div><div class="form-sec-title">Jadwal Jam Absensi Khusus (Opsional)</div><div class="form-sec-hint">Kosongkan kolom jika pegawai mengikuti jadwal kantor utama.</div></div></div>',
    '<div class="grid-2">',
    '<div><label class="field">Jam Masuk Khusus</label><input type="time" id="empStart"></div>',
    '<div><label class="field">Jam Pulang Khusus</label><input type="time" id="empEnd"></div>',
    '<div><label class="field">Toleransi Terlambat (Menit)</label><input type="number" id="empTol" min="0" max="180" placeholder="Ikut default"></div>',
    '<div><label class="field">Hari Kerja Khusus</label><select id="empDays"><option value="">Ikut Default Kantor</option><option value="Senin - Jumat">Senin - Jumat (5 Hari)</option><option value="Senin - Sabtu">Senin - Sabtu (6 Hari)</option><option value="Shift Harian">Setiap Hari (Shift)</option></select></div>',
    '</div></div>',
    '<div class="form-section"><div class="form-sec-head"><div class="form-sec-ico emerald"><svg class="ico" style="width:15px;height:15px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg></div><div><div class="form-sec-title">Lokasi Absen / Pos Jaga Khusus (Opsional)</div><div class="form-sec-hint">Contoh: Pos Kantor Gubernur, Pos DPRD, atau lokasi tugas lain.</div></div></div>',
    '<div class="grid-2">',
    '<div><label class="field">Nama Pos / Lokasi</label><input type="text" id="empOfficeName" placeholder="Contoh: Pos Kantor Gubernur"></div>',
    '<div><label class="field">Radius Toleransi (Meter)</label><input type="number" id="empRadius" min="10" max="5000" placeholder="Ikut default"></div>',
    '<div><label class="field">Latitude</label><input type="number" step="0.000001" id="empLat" placeholder="-0.897553"></div>',
    '<div><label class="field">Longitude</label><input type="number" step="0.000001" id="empLng" placeholder="119.878073"></div>',
    '</div>',
    '<div class="btn-row"><button type="button" class="btn btn-outline btn-sm" onclick="useEmpBrowserGps()">Gunakan GPS Saat Ini</button><button type="button" class="btn btn-outline btn-sm" onclick="copyGlobalLocationToEmp()">Salin Lokasi Kantor Utama</button><button type="button" class="btn btn-outline btn-sm" onclick="previewEmpMap()">Lihat di Google Maps</button></div>',
    '</div>',
    '<div class="form-section" id="empDeviceSec" style="display:none"><div class="form-sec-head"><div class="form-sec-ico"><svg class="ico" style="width:15px;height:15px" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="5" y="2" width="14" height="20" rx="2"/><line x1="12" y1="18" x2="12.01" y2="18"/></svg></div><div><div class="form-sec-title">Perangkat Login Terdaftar (1 NIP = 1 HP)</div><div class="form-sec-hint">Reset jika pegawai berganti perangkat HP.</div></div></div>',
    '<div style="display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:12px"><div><div id="empDevStatus" style="font-size:13px;font-weight:700;color:var(--text)">Belum terikat perangkat</div><div id="empDevMeta" style="font-size:11.5px;color:var(--muted);margin-top:2px">-</div></div><button type="button" class="btn btn-danger btn-sm" id="empResetDevBtn" onclick="resetDeviceFromModal()">Reset Perangkat</button></div></div>',
    '</div>',
    '<div class="modal-footer"><button type="button" class="btn btn-outline" onclick="closeEmpModal()">Batal</button><button type="button" class="btn btn-primary" id="empSaveBtn" onclick="saveEmployee()">Simpan Data Pegawai</button></div>',
    '</div></div>',
    /* MODAL: TAMBAH / EDIT CUTI & DINAS LUAR */
    '<div id="leaveModal" class="modal-backdrop" onclick="if(event.target===this)closeLeaveModal()"><div class="modal-dialog">',
    '<div class="modal-header"><div class="modal-hdr-left"><div class="modal-hdr-ico"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg></div><div><div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap"><h3 class="modal-title" id="lvFormTitle">Tambah Cuti / Dinas Luar</h3><span class="badge b-navy" id="lvEditBadge" style="display:none">Mode Edit</span></div><p class="modal-sub">Dinas Luar bebas lokasi GPS. Cuti menonaktifkan presensi sementara.</p></div></div><button class="modal-close" onclick="closeLeaveModal()" aria-label="Tutup">&times;</button></div>',
    '<div class="modal-body"><input type="hidden" id="lvId">',
    '<div class="form-section"><div class="grid-2">',
    '<div style="grid-column:1/-1"><label class="field">Pilih Pegawai Terdaftar</label><select id="lvEmpSel" onchange="onSelectLeaveEmp()"><option value="">-- Pilih atau isi NIP manual --</option></select></div>',
    '<div><label class="field">NIP Pegawai *</label><input type="text" id="lvNip" placeholder="NIP pegawai"></div>',
    '<div><label class="field">Nama Pegawai *</label><input type="text" id="lvNama" placeholder="Nama lengkap pegawai"></div>',
    '<div><label class="field">Jenis *</label><select id="lvJenis"><option value="DINAS_LUAR">Dinas Luar (Bebas Lokasi Absen)</option><option value="CUTI">Cuti (Tidak Perlu Absen)</option></select></div>',
    '<div><label class="field">Status</label><select id="lvStatus"><option value="AKTIF">Aktif</option><option value="BATAL">Dibatalkan</option></select></div>',
    '<div><label class="field">Tanggal Mulai *</label><input type="date" id="lvStart"></div>',
    '<div><label class="field">Tanggal Selesai *</label><input type="date" id="lvEnd"></div>',
    '<div style="grid-column:1/-1"><label class="field">Keterangan / No. SPT / Alasan</label><input type="text" id="lvKet" placeholder="Contoh: Pengamanan Kunker / Cuti Tahunan"></div>',
    '</div></div></div>',
    '<div class="modal-footer"><button type="button" class="btn btn-outline" onclick="closeLeaveModal()">Batal</button><button type="button" class="btn btn-primary" id="lvSaveBtn" onclick="saveLeave()">Simpan Cuti / Dinas Luar</button></div>',
    '</div></div>',
    /* MODAL: TAMBAH / EDIT HARI LIBUR */
    '<div id="holidayModal" class="modal-backdrop" onclick="if(event.target===this)closeHolidayModal()"><div class="modal-dialog sm">',
    '<div class="modal-header"><div class="modal-hdr-left"><div class="modal-hdr-ico"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/><path d="M9 16l2 2 4-4"/></svg></div><div><h3 class="modal-title" id="holFormTitle">Tambah Hari Libur</h3><p class="modal-sub">Tampilan pegawai otomatis bertuliskan Selamat Berlibur.</p></div></div><button class="modal-close" onclick="closeHolidayModal()" aria-label="Tutup">&times;</button></div>',
    '<div class="modal-body"><input type="hidden" id="holId">',
    '<div class="form-section"><div class="grid-2">',
    '<div><label class="field">Tanggal *</label><input type="date" id="holDate"></div>',
    '<div><label class="field">Jenis</label><select id="holJenis"><option value="NASIONAL">Libur Nasional</option><option value="CUTI_BERSAMA">Cuti Bersama</option><option value="LOKAL">Libur Lokal / Daerah</option></select></div>',
    '<div style="grid-column:1/-1"><label class="field">Nama Hari Libur *</label><input type="text" id="holNama" placeholder="Contoh: Hari Raya Natal / HUT Prov. Sulteng"></div>',
    '<div style="grid-column:1/-1"><label class="field">Status</label><select id="holStatus"><option value="AKTIF">Aktif (Selamat Berlibur)</option><option value="NONAKTIF">Nonaktif (Tetap Masuk)</option></select></div>',
    '</div></div></div>',
    '<div class="modal-footer"><button type="button" class="btn btn-outline" onclick="closeHolidayModal()">Batal</button><button type="button" class="btn btn-primary" id="holSaveBtn" onclick="saveHoliday()">Simpan Hari Libur</button></div>',
    '</div></div>',
    /* MODAL: UBAH AKUN ADMIN */
    '<div id="accountModal" class="modal-backdrop" onclick="if(event.target===this)closeAccountModal()"><div class="modal-dialog sm">',
    '<div class="modal-header"><div class="modal-hdr-left"><div class="modal-hdr-ico"><svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg></div><div><h3 class="modal-title">Ubah Akun Admin</h3><p class="modal-sub">Perbarui username atau password login.</p></div></div><button class="modal-close" onclick="closeAccountModal()" aria-label="Tutup">&times;</button></div>',
    '<div class="modal-body"><div id="accErr" class="login-err"></div>',
    '<div class="login-field"><label class="field">Password Lama</label><input type="password" id="accOldPass" placeholder="Password saat ini"></div>',
    '<div class="login-field"><label class="field">Username Baru</label><input type="text" id="accNewUser" placeholder="Username baru"></div>',
    '<div class="login-field" style="margin-bottom:0"><label class="field">Password Baru (min. 6 karakter)</label><input type="password" id="accNewPass" placeholder="Password baru"></div></div>',
    '<div class="modal-footer"><button type="button" class="btn btn-outline" onclick="closeAccountModal()">Tutup</button><button type="button" class="btn btn-primary" onclick="submitChangePassword()">Simpan Perubahan</button></div>',
    '</div></div>',
    '<script>',
    'var NEUTRAL_RECORDS=[],EMPLOYEES=[],LEAVES=[],HOLIDAYS=[],WEEKEND_HOLIDAY=true,EMP_FILTER="ALL",DEV_FILTER="ALL",HOL_FILTER="ALL",TODAY_STR="",GLOBAL_CFG={},ADMIN_TOKEN="",ADMIN_USER="",NEEDS_SETUP=' + (needsSetup ? 'true' : 'false') + ',REQ_API_SECRET=' + (reqApiSecret ? 'true' : 'false') + ',SESS_KEY="b_integ_adm_token",G=function(i){return document.getElementById(i)};',
    'var PAGE_META={laporan:{title:"Overview Presensi",sub:"Pantau kehadiran, tren harian, dan cetak laporan pegawai."},pegawai:{title:"Data Pegawai",sub:"Kelola pegawai, jadwal shift khusus, dan titik pos jaga."},perangkat:{title:"Perangkat & Reset",sub:"Pantau perangkat (HP) terdaftar dan reset kunci 1 NIP = 1 HP."},izin:{title:"Cuti & Dinas Luar",sub:"Atur izin cuti dan penugasan dinas luar bebas lokasi."},libur:{title:"Hari Libur",sub:"Atur libur akhir pekan (Sabtu/Minggu), libur nasional, dan cuti bersama."},waktu:{title:"Atur Waktu Absensi",sub:"Konfigurasi jam masuk, jam pulang, dan toleransi kantor."},lokasi:{title:"Lokasi Geofence",sub:"Tentukan koordinat dan radius GPS kantor utama."}};',
    'window.addEventListener("DOMContentLoaded",function(){try{ADMIN_TOKEN=sessionStorage.getItem(SESS_KEY)||"";}catch(e){}updateLoginModeUi();if(ADMIN_TOKEN){initPortal(true);}else{showLoginScreen("");}});',
    'document.addEventListener("keydown",function(ev){if(ev.key==="Escape"){closeEmpModal();closeLeaveModal();closeHolidayModal();closeAccountModal();toggleSidebar(false);}});',
    'function toggleSidebar(open){G("sidebar").classList.toggle("open",!!open);G("sidebarScrim").classList.toggle("open",!!open);}',
    'function togglePw(id,btn){var el=G(id);if(el.type==="password"){el.type="text";btn.textContent="Tutup";}else{el.type="password";btn.textContent="Lihat";}}',
    'function setAdminName(name){ADMIN_USER=name||"admin";G("adminUserBadge").textContent=ADMIN_USER;G("sideAvatar").textContent=(ADMIN_USER.charAt(0)||"A").toUpperCase();}',
    'function updateLoginModeUi(){G("loginTitle").textContent=NEEDS_SETUP?"Aktivasi Akun Admin Pertama":"Login Dashboard Admin";G("loginSub").textContent=NEEDS_SETUP?"Belum ada akun admin terdaftar. Buat username dan password untuk mengamankan Dashboard.":"Masuk dengan akun administrator untuk mengelola laporan, pegawai, lokasi, dan cuti/dinas luar.";G("loginConfirmWrap").style.display=NEEDS_SETUP?"block":"none";G("loginSecretWrap").style.display=(NEEDS_SETUP&&REQ_API_SECRET)?"block":"none";G("loginSubmitBtn").textContent=NEEDS_SETUP?"Buat Akun & Masuk":"Masuk Dashboard";}',
    'function showLoginScreen(errMsg){G("appShell").style.display="none";G("loginScreen").style.display="flex";updateLoginModeUi();var eb=G("loginErr");if(errMsg){eb.textContent=errMsg;eb.style.display="block";}else{eb.style.display="none";}}',
    'function submitLoginForm(ev){if(ev)ev.preventDefault();var u=G("loginUser").value.trim(),p=G("loginPass").value,btn=G("loginSubmitBtn");G("loginErr").style.display="none";if(!u||!p){showLoginScreen("Username dan password wajib diisi.");return false;}btn.disabled=true;btn.textContent="Memproses...";if(NEEDS_SETUP){var cf=G("loginPassConfirm").value,ak=G("loginApiSecret").value.trim();google.script.run.withSuccessHandler(function(res){btn.disabled=false;updateLoginModeUi();if(!res||!res.ok){showLoginScreen((res&&res.message)||"Gagal membuat akun admin.");return;}NEEDS_SETUP=false;ADMIN_TOKEN=res.token;setAdminName(res.username);try{sessionStorage.setItem(SESS_KEY,ADMIN_TOKEN);}catch(e){}initPortal(false);}).withFailureHandler(function(err){btn.disabled=false;updateLoginModeUi();showLoginScreen("Error: "+err.message);}).webSetupAdmin({username:u,password:p,confirmPassword:cf,apiKey:ak});}else{google.script.run.withSuccessHandler(function(res){btn.disabled=false;updateLoginModeUi();if(!res||!res.ok){if(res&&res.needsSetup)NEEDS_SETUP=true;showLoginScreen((res&&res.message)||"Login gagal.");return;}ADMIN_TOKEN=res.token;setAdminName(res.username);try{sessionStorage.setItem(SESS_KEY,ADMIN_TOKEN);}catch(e){}initPortal(false);}).withFailureHandler(function(err){btn.disabled=false;updateLoginModeUi();showLoginScreen("Error: "+err.message);}).webAdminLogin({username:u,password:p});}return false;}',
    'function logoutAdmin(){var oldTok=ADMIN_TOKEN;ADMIN_TOKEN="";ADMIN_USER="";try{sessionStorage.removeItem(SESS_KEY);}catch(e){}if(oldTok){google.script.run.webAdminLogout(oldTok);}G("loginPass").value="";toggleSidebar(false);showLoginScreen("");}',
    'function openAccountModal(){toggleSidebar(false);G("accErr").style.display="none";G("accOldPass").value="";G("accNewUser").value=ADMIN_USER||"admin";G("accNewPass").value="";G("accountModal").classList.add("open");}',
    'function closeAccountModal(){G("accountModal").classList.remove("open");}',
    'function submitChangePassword(){var eb=G("accErr");eb.style.display="none";google.script.run.withSuccessHandler(function(res){if(!res||!res.ok){eb.textContent=(res&&res.message)||"Gagal memperbarui akun.";eb.style.display="block";if(res&&res.requiresAuth)handleSessionExpired();return;}ADMIN_TOKEN=res.token;setAdminName(res.username);try{sessionStorage.setItem(SESS_KEY,ADMIN_TOKEN);}catch(e){}closeAccountModal();showToast(res.message,true);}).withFailureHandler(function(err){eb.textContent="Error: "+err.message;eb.style.display="block";}).webChangeAdminPassword({adminToken:ADMIN_TOKEN,oldPassword:G("accOldPass").value,newUsername:G("accNewUser").value.trim(),newPassword:G("accNewPass").value});}',
    'function handleSessionExpired(){ADMIN_TOKEN="";try{sessionStorage.removeItem(SESS_KEY);}catch(e){}closeEmpModal();closeLeaveModal();closeHolidayModal();closeAccountModal();showLoginScreen("Sesi login Anda telah berakhir. Silakan masuk kembali.");}',
    'function initPortal(silentFail){google.script.run.withSuccessHandler(function(res){if(!res){showLoginScreen(silentFail?"":"Gagal membaca respons dashboard dari server. Coba refresh atau Deploy versi baru di Apps Script.");return;}if(!res.ok){if(res.needsSetup)NEEDS_SETUP=true;if(res.requiresAuth){ADMIN_TOKEN="";try{sessionStorage.removeItem(SESS_KEY);}catch(e){}}showLoginScreen(silentFail?"":(res.message||"Silakan login kembali."));return;}G("loginPass").value="";G("loginScreen").style.display="none";G("appShell").style.display="block";setAdminName(res.adminUsername||ADMIN_USER||"admin");TODAY_STR=res.today||"";G("ssName").textContent="Halo "+ADMIN_USER+", database: "+res.spreadsheetName;G("fStart").value=res.today;G("fEnd").value=res.today;G("lvStart").value=res.today;G("lvEnd").value=res.today;GLOBAL_CFG=res.config||{};applyConfigToUi(res.config);populateDivisions(res.divisions||[]);renderReport(res.summary,res.records);EMPLOYEES=res.employees||[];renderEmployees();renderDevices();populateLeaveEmpSelect();LEAVES=res.leaves||[];renderLeaves();HOLIDAYS=res.holidays||[];WEEKEND_HOLIDAY=(res.weekendHoliday!==false);renderHolidays();}).withFailureHandler(function(err){showLoginScreen("Error: "+err.message);}).webGetInitialData({adminToken:ADMIN_TOKEN});}',
    'function fmtHM(v,fb){var m=String(v||"").match(/\\b(\\d{1,2})[:.](\\d{2})\\b/);if(!m)return fb;return String(Number(m[1])).padStart(2,"0")+":"+m[2];}',
    'function syncSubuhUi(on){var c=G("subuhCard"),b=G("subuhStatusBadge"),l=G("subuhToggleLbl"),h=G("subuhHintText"),s=G("cfgSubuhStart"),e=G("cfgSubuhEnd"),n=G("cfgSubuhNote");if(c)c.classList.toggle("is-on",Boolean(on));if(b){b.className="badge "+(on?"b-ok":"b-out");b.textContent=on?"AKTIF":"NONAKTIF";}if(l)l.textContent=on?"Aktif":"Nonaktif";if(s)s.disabled=!on;if(e)e.disabled=!on;if(n)n.disabled=!on;if(h)h.textContent=on?("Aktif setiap pukul "+fmtHM(s?s.value:"04:30","04:30")+" – "+fmtHM(e?e.value:"06:00","06:00")+" WITA."):"Saat ini nonaktif. Geser sakelar untuk mengaktifkan.";}',
    'function onToggleSubuhBerkah(){var el=G("cfgSubuhEnabled"),on=Boolean(el&&el.checked);syncSubuhUi(on);var payload={adminToken:ADMIN_TOKEN,subuhBerkahEnabled:on?"YA":"TIDAK",subuhBerkahStart:G("cfgSubuhStart").value||"04:30",subuhBerkahEnd:G("cfgSubuhEnd").value||"06:00",subuhBerkahNote:G("cfgSubuhNote").value.trim()};google.script.run.withSuccessHandler(function(res){if(res&&res.ok){applyConfigToUi(res.config);showToast(on?"Absen Subuh Berkah diaktifkan.":"Absen Subuh Berkah dinonaktifkan.",true);}else{if(el)el.checked=!on;syncSubuhUi(!on);if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal mengubah status Subuh Berkah.",false);}}).withFailureHandler(function(err){if(el)el.checked=!on;syncSubuhUi(!on);showToast("Error: "+err.message,false);}).webSaveSettings(payload);}',
    'function applyConfigToUi(cfg){if(!cfg)return;GLOBAL_CFG=cfg;var ws=fmtHM(cfg.workStart,"08:00"),we=fmtHM(cfg.workEnd,"16:00"),sbOn=Boolean(cfg.subuhBerkahEnabled),sbS=fmtHM(cfg.subuhBerkahStart,"04:30"),sbE=fmtHM(cfg.subuhBerkahEnd,"06:00");G("officeBadge").textContent=cfg.officeName+" ("+ws+" – "+we+")"+(sbOn?(" • Subuh Berkah "+sbS+"–"+sbE):"");G("cfgWorkStart").value=ws;G("cfgWorkEnd").value=we;G("cfgTolerance").value=cfg.lateToleranceMinutes!=null?cfg.lateToleranceMinutes:15;G("cfgWorkDays").value=cfg.workDays||"Senin - Jumat";if(G("cfgSubuhEnabled"))G("cfgSubuhEnabled").checked=sbOn;if(G("cfgSubuhStart"))G("cfgSubuhStart").value=sbS;if(G("cfgSubuhEnd"))G("cfgSubuhEnd").value=sbE;if(G("cfgSubuhNote"))G("cfgSubuhNote").value=cfg.subuhBerkahNote!=null?cfg.subuhBerkahNote:"Sholat Subuh Berjamaah";syncSubuhUi(sbOn);G("cfgOfficeName").value=cfg.officeName||"Kantor Satpol PP Prov. Sulteng";G("cfgRadius").value=cfg.radiusMeters||100;G("cfgLat").value=cfg.latitude||-0.897553;G("cfgLng").value=cfg.longitude||119.878073;}',
    'function populateDivisions(divs){var sel=G("fDiv");sel.innerHTML="<option value=\\"ALL\\">Semua Unit</option>";divs.forEach(function(d){var opt=document.createElement("option");opt.value=d;opt.textContent=d;sel.appendChild(opt);});}',
    'function switchTab(id,btn){document.querySelectorAll(".panel").forEach(function(p){p.classList.remove("active");});document.querySelectorAll(".nav-item[data-tab]").forEach(function(b){b.classList.remove("active");});G("tab-"+id).classList.add("active");if(btn)btn.classList.add("active");var meta=PAGE_META[id];if(meta){G("pageTitle").textContent=meta.title;G("ssName").textContent=meta.sub;}G("hdrExportBtn").style.display=id==="laporan"?"inline-flex":"none";G("hdrAddEmpBtn").style.display=id==="pegawai"?"inline-flex":"none";G("hdrAddLeaveBtn").style.display=id==="izin"?"inline-flex":"none";if(G("hdrAddHolidayBtn"))G("hdrAddHolidayBtn").style.display=id==="libur"?"inline-flex":"none";toggleSidebar(false);if(id==="pegawai")renderEmployees();if(id==="perangkat")renderDevices();if(id==="izin"){populateLeaveEmpSelect();renderLeaves();}if(id==="libur")renderHolidays();}',
    /* CUTI & DINAS LUAR */
    'function populateLeaveEmpSelect(){var sel=G("lvEmpSel");if(!sel)return;sel.innerHTML="<option value=\\"\\">-- Pilih atau isi NIP manual --</option>"+EMPLOYEES.map(function(e){return "<option value=\\""+esc(e.nip)+"\\">"+esc(e.nama)+" ("+esc(e.nip)+")</option>";}).join("");}',
    'function onSelectLeaveEmp(){var nip=G("lvEmpSel").value;if(!nip)return;for(var i=0;i<EMPLOYEES.length;i++){if(EMPLOYEES[i].nip===nip){G("lvNip").value=EMPLOYEES[i].nip;G("lvNama").value=EMPLOYEES[i].nama;break;}}}',
    'function openLeaveModal(){resetLeaveForm();populateLeaveEmpSelect();G("leaveModal").classList.add("open");}',
    'function closeLeaveModal(){G("leaveModal").classList.remove("open");}',
    'function loadLeaves(){google.script.run.withSuccessHandler(function(res){if(!res||!res.ok){if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal memuat data",false);return;}LEAVES=res.leaves||[];renderLeaves();}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webGetLeaves({adminToken:ADMIN_TOKEN});}',
    'function renderLeaves(){var total=LEAVES.length,actToday=0,dl=0,cu=0;LEAVES.forEach(function(l){if(l.status==="AKTIF"&&TODAY_STR&&TODAY_STR>=l.mulai&&TODAY_STR<=l.selesai)actToday++;if(l.jenis==="DINAS_LUAR")dl++;else if(l.jenis==="CUTI")cu++;});G("lkTotal").textContent=total;G("lkToday").textContent=actToday;G("lkDL").textContent=dl;G("lkCuti").textContent=cu;var fj=G("lvFilterJenis").value,q=(G("lvSearch").value||"").toLowerCase().trim();var list=LEAVES.filter(function(l){if(fj!=="ALL"&&l.jenis!==fj)return false;if(q&&(l.nip+" "+l.nama+" "+l.keterangan).toLowerCase().indexOf(q)===-1)return false;return true;});G("lvCountLabel").textContent=list.length+" data";var tb=G("lvBody");if(!list.length){tb.innerHTML="<tr><td colspan=\\"6\\"><div class=\\"empty-state\\"><div class=\\"empty-ico\\"><svg class=\\"ico\\" viewBox=\\"0 0 24 24\\" fill=\\"none\\" stroke=\\"currentColor\\" stroke-width=\\"2\\"><rect x=\\"3\\" y=\\"4\\" width=\\"18\\" height=\\"18\\" rx=\\"2\\"/><line x1=\\"16\\" y1=\\"2\\" x2=\\"16\\" y2=\\"6\\"/><line x1=\\"8\\" y1=\\"2\\" x2=\\"8\\" y2=\\"6\\"/></svg></div><div style=\\"font-weight:700;color:var(--text)\\">Belum ada pengaturan cuti atau dinas luar</div><div style=\\"font-size:12px;margin-top:4px\\">Klik tombol Tambah Cuti / DL untuk membuat jadwal baru.</div></div></td></tr>";return;}tb.innerHTML=list.map(function(l){var jb=l.jenis==="DINAS_LUAR"?"<span class=\\"badge b-ok\\">DINAS LUAR</span>":"<span class=\\"badge b-late\\">CUTI</span>";var activeToday=l.status==="AKTIF"&&TODAY_STR&&TODAY_STR>=l.mulai&&TODAY_STR<=l.selesai;var st=l.status!=="AKTIF"?"<span class=\\"badge b-out\\">Dibatalkan</span>":(activeToday?"<span class=\\"badge b-ok\\">Aktif Hari Ini</span>":"<span class=\\"badge b-navy\\">Terjadwal</span>");var lid=esc(l.id).replace(/\'/g,"&#39;");var init=(String(l.nama||"P").trim().charAt(0)||"P").toUpperCase();return "<tr><td><div class=\\"emp-cell\\"><div class=\\"emp-av\\">"+init+"</div><div><b style=\\"color:var(--text)\\">"+esc(l.nama)+"</b><div class=\\"mono\\" style=\\"font-size:11px;color:var(--muted)\\">"+esc(l.nip)+"</div></div></div></td><td>"+jb+"</td><td class=\\"mono\\" style=\\"font-size:12px\\">"+esc(l.mulai)+" s/d "+esc(l.selesai)+"</td><td>"+esc(l.keterangan||"-")+"</td><td>"+st+"</td><td style=\\"text-align:right\\"><div style=\\"display:inline-flex;gap:6px\\"><button class=\\"btn btn-outline btn-sm\\" data-id=\\""+lid+"\\" onclick=\\"editLeave(this.getAttribute(\'data-id\'))\\">Edit</button><button class=\\"btn btn-danger btn-sm\\" data-id=\\""+lid+"\\" onclick=\\"removeLeave(this.getAttribute(\'data-id\'))\\">Hapus</button></div></td></tr>";}).join("");}',
    'function editLeave(id){var l=null;for(var i=0;i<LEAVES.length;i++){if(LEAVES[i].id===id){l=LEAVES[i];break;}}if(!l)return;populateLeaveEmpSelect();G("lvId").value=l.id;G("lvNip").value=l.nip;G("lvNama").value=l.nama;G("lvJenis").value=l.jenis;G("lvStart").value=l.mulai;G("lvEnd").value=l.selesai;G("lvKet").value=l.keterangan||"";G("lvStatus").value=l.status||"AKTIF";G("lvEmpSel").value=l.nip;G("lvFormTitle").textContent="Edit: "+l.nama;G("lvEditBadge").style.display="inline-flex";G("lvSaveBtn").textContent="Perbarui Pengaturan";G("leaveModal").classList.add("open");}',
    'function resetLeaveForm(){G("lvId").value="";G("lvEmpSel").value="";G("lvNip").value="";G("lvNama").value="";G("lvJenis").value="DINAS_LUAR";G("lvStart").value=TODAY_STR;G("lvEnd").value=TODAY_STR;G("lvKet").value="";G("lvStatus").value="AKTIF";G("lvFormTitle").textContent="Tambah Cuti / Dinas Luar";G("lvEditBadge").style.display="none";G("lvSaveBtn").textContent="Simpan Cuti / Dinas Luar";}',
    'function saveLeave(){var payload={adminToken:ADMIN_TOKEN,id:G("lvId").value.trim(),nip:G("lvNip").value.trim(),nama:G("lvNama").value.trim(),jenis:G("lvJenis").value,mulai:G("lvStart").value,selesai:G("lvEnd").value,keterangan:G("lvKet").value.trim(),status:G("lvStatus").value};var b=G("lvSaveBtn");b.disabled=true;google.script.run.withSuccessHandler(function(res){b.disabled=false;if(res&&res.ok){LEAVES=res.leaves||[];renderLeaves();closeLeaveModal();resetLeaveForm();showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal menyimpan.",false);}}).withFailureHandler(function(err){b.disabled=false;showToast("Error: "+err.message,false);}).webSaveLeave(payload);}',
    'function removeLeave(id){if(!confirm("Hapus pengaturan cuti/dinas luar ini?"))return;google.script.run.withSuccessHandler(function(res){if(res&&res.ok){LEAVES=res.leaves||[];renderLeaves();if(G("lvId").value===id)resetLeaveForm();showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal menghapus.",false);}}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webDeleteLeave({adminToken:ADMIN_TOKEN,id:id});}',
    /* HARI LIBUR NASIONAL & AKHIR PEKAN */
    'function setHolFilter(f,btn){HOL_FILTER=f;document.querySelectorAll("#holFilterPills .pill-btn").forEach(function(b){b.classList.remove("active");});if(btn)btn.classList.add("active");renderHolidays();}',
    'function openHolidayModal(){resetHolidayForm();G("holidayModal").classList.add("open");}',
    'function closeHolidayModal(){G("holidayModal").classList.remove("open");}',
    'function resetHolidayForm(){G("holId").value="";G("holDate").value=TODAY_STR||"";G("holNama").value="";G("holJenis").value="NASIONAL";G("holStatus").value="AKTIF";G("holFormTitle").textContent="Tambah Hari Libur";G("holSaveBtn").textContent="Simpan Hari Libur";}',
    'function loadHolidays(){google.script.run.withSuccessHandler(function(res){if(!res||!res.ok){if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal memuat hari libur",false);return;}HOLIDAYS=res.holidays||[];WEEKEND_HOLIDAY=(res.weekendHoliday!==false);renderHolidays();}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webGetHolidays({adminToken:ADMIN_TOKEN});}',
    'function renderHolidays(){var tot=HOLIDAYS.length,nas=0,oth=0;HOLIDAYS.forEach(function(h){if(h.jenis==="NASIONAL")nas++;else oth++;});if(G("hkTotal"))G("hkTotal").textContent=tot;if(G("hkNas"))G("hkNas").textContent=nas;if(G("hkOther"))G("hkOther").textContent=oth;if(G("hkWeekend"))G("hkWeekend").textContent=WEEKEND_HOLIDAY?"Libur":"Masuk";if(G("cfgWeekendHoliday"))G("cfgWeekendHoliday").value=WEEKEND_HOLIDAY?"YA":"TIDAK";var q=((G("holSearch")&&G("holSearch").value)||"").toLowerCase().trim();var list=HOLIDAYS.filter(function(h){if(HOL_FILTER!=="ALL"&&h.jenis!==HOL_FILTER)return false;if(q&&(h.tanggal+" "+h.nama+" "+h.jenis).toLowerCase().indexOf(q)===-1)return false;return true;});if(G("holCountLabel"))G("holCountLabel").textContent=list.length+" hari";var tb=G("holBody");if(!tb)return;if(!list.length){tb.innerHTML="<tr><td colspan=\\"5\\"><div class=\\"empty-state\\"><div style=\\"font-weight:700;color:var(--text)\\">Belum ada daftar hari libur</div><div style=\\"font-size:12px;margin:4px 0 12px\\">Klik Muat Libur Nasional 2027 atau Tambah Hari Libur.</div></div></td></tr>";return;}tb.innerHTML=list.map(function(h){var jb=h.jenis==="NASIONAL"?"<span class=\\"badge b-ok\\">NASIONAL</span>":(h.jenis==="CUTI_BERSAMA"?"<span class=\\"badge b-late\\">CUTI BERSAMA</span>":"<span class=\\"badge b-navy\\">LOKAL</span>");var st=h.status==="AKTIF"?"<span class=\\"badge b-ok\\">Aktif</span>":"<span class=\\"badge b-out\\">Nonaktif</span>";var hid=esc(h.id).replace(/\'/g,"&#39;");var todayTag=(TODAY_STR&&h.tanggal===TODAY_STR)?" <span class=\\"badge b-late\\">Hari Ini</span>":"";return "<tr><td class=\\"mono\\"><b>"+esc(h.tanggal)+"</b>"+todayTag+"</td><td><b>"+esc(h.nama)+"</b></td><td>"+jb+"</td><td>"+st+"</td><td style=\\"text-align:right\\"><div style=\\"display:inline-flex;gap:6px\\"><button class=\\"btn btn-outline btn-sm\\" data-id=\\""+hid+"\\" onclick=\\"editHoliday(this.getAttribute(\'data-id\'))\\">Edit</button><button class=\\"btn btn-danger btn-sm\\" data-id=\\""+hid+"\\" onclick=\\"removeHoliday(this.getAttribute(\'data-id\'))\\">Hapus</button></div></td></tr>";}).join("");}',
    'function editHoliday(id){var h=null;for(var i=0;i<HOLIDAYS.length;i++){if(HOLIDAYS[i].id===id){h=HOLIDAYS[i];break;}}if(!h)return;G("holId").value=h.id;G("holDate").value=h.tanggal;G("holNama").value=h.nama;G("holJenis").value=h.jenis||"NASIONAL";G("holStatus").value=h.status||"AKTIF";G("holFormTitle").textContent="Edit Hari Libur";G("holSaveBtn").textContent="Perbarui Hari Libur";G("holidayModal").classList.add("open");}',
    'function saveHoliday(){var payload={adminToken:ADMIN_TOKEN,id:G("holId").value.trim(),tanggal:G("holDate").value,nama:G("holNama").value.trim(),jenis:G("holJenis").value,status:G("holStatus").value};var b=G("holSaveBtn");b.disabled=true;google.script.run.withSuccessHandler(function(res){b.disabled=false;if(res&&res.ok){HOLIDAYS=res.holidays||[];WEEKEND_HOLIDAY=(res.weekendHoliday!==false);renderHolidays();closeHolidayModal();resetHolidayForm();showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal menyimpan hari libur.",false);}}).withFailureHandler(function(err){b.disabled=false;showToast("Error: "+err.message,false);}).webSaveHoliday(payload);}',
    'function removeHoliday(id){if(!confirm("Hapus hari libur ini dari daftar?"))return;google.script.run.withSuccessHandler(function(res){if(res&&res.ok){HOLIDAYS=res.holidays||[];renderHolidays();showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal menghapus hari libur.",false);}}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webDeleteHoliday({adminToken:ADMIN_TOKEN,id:id});}',
    'function seedNationalHolidays(){google.script.run.withSuccessHandler(function(res){if(res&&res.ok){HOLIDAYS=res.holidays||[];WEEKEND_HOLIDAY=(res.weekendHoliday!==false);renderHolidays();showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal memuat libur nasional.",false);}}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webSeedNationalHolidays({adminToken:ADMIN_TOKEN});}',
    'function saveWeekendHoliday(){var en=G("cfgWeekendHoliday").value==="YA";google.script.run.withSuccessHandler(function(res){if(res&&res.ok){WEEKEND_HOLIDAY=Boolean(res.weekendHoliday);HOLIDAYS=res.holidays||HOLIDAYS;renderHolidays();showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal menyimpan pengaturan akhir pekan.",false);}}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webSaveWeekendHoliday({adminToken:ADMIN_TOKEN,enabled:en});}',
    /* DATA PEGAWAI (MODAL WORKFLOW) */
    'function setEmpFilter(f,btn){EMP_FILTER=f;document.querySelectorAll("#empFilterPills .pill-btn").forEach(function(b){b.classList.remove("active");});if(btn)btn.classList.add("active");renderEmployees();}',
    'function openEmpModal(){resetEmpForm();G("empModal").classList.add("open");setTimeout(function(){G("empNip").focus();},80);}',
    'function closeEmpModal(){G("empModal").classList.remove("open");}',
    'function setDevFilter(f,btn){DEV_FILTER=f;document.querySelectorAll("#devFilterPills .pill-btn").forEach(function(b){b.classList.remove("active");});if(btn)btn.classList.add("active");renderDevices();}',
    'function renderDevices(){var tot=EMPLOYEES.length,bound=0;EMPLOYEES.forEach(function(e){if(e.deviceBound)bound++;});if(G("dkTotal"))G("dkTotal").textContent=tot;if(G("dkBound"))G("dkBound").textContent=bound;if(G("dkUnbound"))G("dkUnbound").textContent=Math.max(0,tot-bound);var tb=G("devBody");if(!tb)return;var q=((G("devSearch")&&G("devSearch").value)||"").toLowerCase().trim();var list=EMPLOYEES.filter(function(e){if(DEV_FILTER==="BOUND"&&!e.deviceBound)return false;if(DEV_FILTER==="UNBOUND"&&e.deviceBound)return false;if(!q)return true;return (e.nip+" "+e.nama+" "+(e.deviceInfo||"")+" "+e.divisi).toLowerCase().indexOf(q)!==-1;});if(G("devCountLabel"))G("devCountLabel").textContent=list.length+" pegawai";if(!list.length){tb.innerHTML="<tr><td colspan=\\"5\\"><div class=\\"empty-state\\"><div style=\\"font-weight:700;color:var(--text)\\">Tidak ada data perangkat sesuai filter</div></div></td></tr>";return;}tb.innerHTML=list.map(function(e){var en=esc(e.nip).replace(/\'/g,"&#39;");var nm=esc(e.nama).replace(/\'/g,"&#39;");var init=(String(e.nama||"P").trim().charAt(0)||"P").toUpperCase();var st=e.deviceBound?"<span class=\\"badge b-ok\\">Terikat</span>":"<span class=\\"badge b-late\\">Belum Login</span>";var dh=e.deviceBound?"<b>"+esc(e.deviceInfo||"Perangkat Terdaftar")+"</b><div class=\\"mono\\" style=\\"font-size:10.5px;color:var(--muted)\\">ID: "+esc(e.deviceIdShort||"-")+"</div>":"<span style=\\"color:var(--muted);font-size:12px\\">Belum ada perangkat terdaftar</span>";var dt=e.deviceBound&&e.deviceBoundAt?"<span class=\\"mono\\" style=\\"font-size:12px\\">"+esc(e.deviceBoundAt)+"</span>":"<span style=\\"color:var(--muted)\\">-</span>";var act=e.deviceBound?"<button class=\\"btn btn-danger btn-sm\\" data-nip=\\""+en+"\\" data-nama=\\""+nm+"\\" onclick=\\"resetDevice(this.getAttribute(\'data-nip\'),this.getAttribute(\'data-nama\'))\\">Reset Perangkat</button>":"<span style=\\"font-size:11.5px;color:var(--muted)\\">Siap login</span>";return "<tr><td><div class=\\"emp-cell\\"><div class=\\"emp-av"+(e.deviceBound?"":" off")+"\\">"+init+"</div><div><b>"+esc(e.nama)+"</b><div class=\\"mono\\" style=\\"font-size:11px;color:var(--muted)\\">"+esc(e.nip)+"</div></div></div></td><td>"+st+"</td><td>"+dh+"</td><td>"+dt+"</td><td style=\\"text-align:right\\">"+act+"</td></tr>";}).join("");}',
    'function resetDevice(nip,nama){if(!confirm("Reset perangkat untuk "+(nama||nip)+" (NIP "+nip+")?\\n\\nSetelah direset, NIP ini dapat login menggunakan perangkat (HP) baru."))return;google.script.run.withSuccessHandler(function(res){if(res&&res.ok){EMPLOYEES=res.employees||[];renderEmployees();renderDevices();if(G("empOrigNip").value===nip){if(G("empDevStatus"))G("empDevStatus").textContent="Belum terikat perangkat";if(G("empDevMeta"))G("empDevMeta").textContent="Pegawai dapat login di perangkat baru.";if(G("empResetDevBtn"))G("empResetDevBtn").disabled=true;}showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal mereset perangkat.",false);}}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webResetEmployeeDevice({adminToken:ADMIN_TOKEN,nip:nip});}',
    'function resetDeviceFromModal(){var nip=G("empOrigNip").value.trim(),nama=G("empNama").value.trim();if(nip)resetDevice(nip,nama);}',
    'function loadEmployees(){google.script.run.withSuccessHandler(function(res){if(!res||!res.ok){if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal memuat pegawai",false);return;}EMPLOYEES=res.employees||[];renderEmployees();renderDevices();}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webGetEmployees({adminToken:ADMIN_TOKEN});}',
    'function renderEmployees(){var tot=EMPLOYEES.length,act=0,cl=0,cs=0;EMPLOYEES.forEach(function(e){if(e.aktif)act++;if(e.hasCustomLocation)cl++;if(e.hasCustomShift)cs++;});G("ekTotal").textContent=tot;G("ekActive").textContent=act;G("ekCustomLoc").textContent=cl;G("ekCustomShift").textContent=cs;var q=(G("empSearch").value||"").toLowerCase().trim();var list=EMPLOYEES.filter(function(e){if(EMP_FILTER==="AKTIF"&&!e.aktif)return false;if(EMP_FILTER==="LOC"&&!e.hasCustomLocation)return false;if(EMP_FILTER==="SHIFT"&&!e.hasCustomShift)return false;if(!q)return true;return (e.nip+" "+e.nama+" "+e.jabatan+" "+e.divisi+" "+e.effectiveOfficeName+" "+(e.deviceInfo||"")).toLowerCase().indexOf(q)!==-1;});G("empCountLabel").textContent=list.length+" pegawai";var tb=G("empBody");if(!list.length){tb.innerHTML="<tr><td colspan=\\"6\\"><div class=\\"empty-state\\"><div class=\\"empty-ico\\"><svg class=\\"ico\\" viewBox=\\"0 0 24 24\\" fill=\\"none\\" stroke=\\"currentColor\\" stroke-width=\\"2\\"><path d=\\"M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2\\"/><circle cx=\\"9\\" cy=\\"7\\" r=\\"4\\"/></svg></div><div style=\\"font-weight:700;color:var(--text)\\">"+(tot?"Tidak ada pegawai sesuai filter":"Belum ada data pegawai")+"</div><div style=\\"font-size:12px;margin:4px 0 12px\\">"+(tot?"Ubah kata kunci pencarian atau pilih filter lain.":"Klik Tambah Data Pegawai untuk mendaftarkan pegawai & pos jaga.")+"</div>"+(tot?"":"<button class=\\"btn btn-primary btn-sm\\" onclick=\\"openEmpModal()\\">+ Tambah Data Pegawai</button>")+"</div></td></tr>";return;}tb.innerHTML=list.map(function(e){var ws=fmtHM(e.effectiveShiftStart,fmtHM(GLOBAL_CFG.workStart,"08:00"));var we=fmtHM(e.effectiveShiftEnd,fmtHM(GLOBAL_CFG.workEnd,"16:00"));var shBadge=e.hasCustomShift?"<span class=\\"badge b-late\\">Khusus</span>":"<span class=\\"badge b-navy\\">Default</span>";var lcBadge=e.hasCustomLocation?"<span class=\\"badge b-late\\">Khusus</span>":"<span class=\\"badge b-navy\\">Kantor</span>";var mapLink=(e.hasCustomLocation&&e.latitude!=null)?" <a href=\\"https://maps.google.com/?q="+e.latitude+","+e.longitude+"\\" target=\\"_blank\\" style=\\"font-size:11px;color:var(--navy-mid);font-weight:700;text-decoration:none\\">Maps &nearr;</a>":"";var stBadge=e.aktif?"<span class=\\"badge b-ok\\">Aktif</span>":"<span class=\\"badge b-out\\">Nonaktif</span>";var en=esc(e.nip).replace(/\'/g,"&#39;");var nm=esc(e.nama).replace(/\'/g,"&#39;");var init=(String(e.nama||"P").trim().charAt(0)||"P").toUpperCase();var dc=e.deviceBound?"<span class=\\"badge b-ok\\">Terikat</span><div style=\\"font-size:11px;color:var(--muted);margin-top:2px;max-width:170px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap\\" title=\\""+esc(e.deviceInfo||"")+"\\">"+esc(e.deviceInfo||"Perangkat Terdaftar")+"</div>":"<span class=\\"badge b-late\\">Belum Login</span>";var rb=e.deviceBound?"<button class=\\"btn btn-outline btn-sm\\" data-nip=\\""+en+"\\" data-nama=\\""+nm+"\\" onclick=\\"resetDevice(this.getAttribute(\'data-nip\'),this.getAttribute(\'data-nama\'))\\">Reset HP</button>":"";return "<tr><td><div class=\\"emp-cell\\"><div class=\\"emp-av"+(e.aktif?"":" off")+"\\">"+init+"</div><div><b style=\\"color:var(--text)\\">"+esc(e.nama)+"</b><div class=\\"mono\\" style=\\"font-size:11px;color:var(--muted)\\">"+esc(e.nip)+"</div><div style=\\"font-size:11.5px;color:var(--muted)\\">"+esc(e.jabatan)+" • "+esc(e.divisi)+"</div></div></div></td><td><div class=\\"mono\\" style=\\"font-weight:700;margin-bottom:3px\\">"+ws+" – "+we+"</div>"+shBadge+(e.lateToleranceMinutes!=null?" <span style=\\"font-size:10.5px;color:var(--muted)\\">tol "+e.lateToleranceMinutes+"m</span>":"")+"</td><td><b style=\\"color:var(--text)\\">"+esc(e.effectiveOfficeName)+"</b><div style=\\"font-size:11.5px;color:var(--muted);margin-top:2px\\">Radius "+e.effectiveRadius+"m "+lcBadge+mapLink+"</div></td><td>"+dc+"</td><td>"+stBadge+"</td><td style=\\"text-align:right\\"><div style=\\"display:inline-flex;gap:6px;flex-wrap:wrap;justify-content:flex-end\\">"+rb+"<button class=\\"btn btn-outline btn-sm\\" data-nip=\\""+en+"\\" onclick=\\"editEmployee(this.getAttribute(\'data-nip\'))\\">Edit</button><button class=\\"btn btn-danger btn-sm\\" data-nip=\\""+en+"\\" onclick=\\"removeEmployee(this.getAttribute(\'data-nip\'))\\">Hapus</button></div></td></tr>";}).join("");}',
    'function editEmployee(nip){var e=null;for(var i=0;i<EMPLOYEES.length;i++){if(EMPLOYEES[i].nip===nip){e=EMPLOYEES[i];break;}}if(!e)return;G("empOrigNip").value=e.nip;G("empNip").value=e.nip;G("empNama").value=e.nama;G("empJabatan").value=e.jabatan==="-"?"":e.jabatan;G("empDivisi").value=e.divisi==="-"?"":e.divisi;G("empAktif").value=e.aktif?"YA":"TIDAK";G("empStart").value=e.shiftStart?fmtHM(e.shiftStart,""):"";G("empEnd").value=e.shiftEnd?fmtHM(e.shiftEnd,""):"";G("empTol").value=e.lateToleranceMinutes!=null?e.lateToleranceMinutes:"";G("empDays").value=e.workDays||"";G("empOfficeName").value=e.officeName||"";G("empRadius").value=e.radiusMeters!=null?e.radiusMeters:"";G("empLat").value=e.latitude!=null?e.latitude:"";G("empLng").value=e.longitude!=null?e.longitude:"";if(G("empDeviceSec")){G("empDeviceSec").style.display="block";G("empDevStatus").textContent=e.deviceBound?(e.deviceInfo||"Perangkat Terdaftar"):"Belum terikat perangkat";G("empDevMeta").textContent=e.deviceBound?("Terdaftar: "+(e.deviceBoundAt||"-")+(e.deviceIdShort?" • ID: "+e.deviceIdShort:"")):"Pegawai dapat login di perangkat baru.";if(G("empResetDevBtn"))G("empResetDevBtn").disabled=!e.deviceBound;}G("empFormTitle").textContent="Edit Data Pegawai: "+e.nama;G("empEditBadge").style.display="inline-flex";G("empSaveBtn").textContent="Perbarui Data Pegawai";G("empModal").classList.add("open");}',
    'function resetEmpForm(){G("empOrigNip").value="";G("empNip").value="";G("empNama").value="";G("empJabatan").value="";G("empDivisi").value="";G("empAktif").value="YA";G("empStart").value="";G("empEnd").value="";G("empTol").value="";G("empDays").value="";G("empOfficeName").value="";G("empRadius").value="";G("empLat").value="";G("empLng").value="";if(G("empDeviceSec"))G("empDeviceSec").style.display="none";G("empFormTitle").textContent="Tambah Data Pegawai";G("empEditBadge").style.display="none";G("empSaveBtn").textContent="Simpan Data Pegawai";}',
    'function saveEmployee(){var payload={adminToken:ADMIN_TOKEN,originalNip:G("empOrigNip").value.trim(),nip:G("empNip").value.trim(),nama:G("empNama").value.trim(),jabatan:G("empJabatan").value.trim(),divisi:G("empDivisi").value.trim(),aktif:G("empAktif").value,shiftStart:G("empStart").value,shiftEnd:G("empEnd").value,lateToleranceMinutes:G("empTol").value,workDays:G("empDays").value,officeName:G("empOfficeName").value.trim(),radiusMeters:G("empRadius").value,latitude:G("empLat").value.trim(),longitude:G("empLng").value.trim()};var b=G("empSaveBtn");b.disabled=true;google.script.run.withSuccessHandler(function(res){b.disabled=false;if(res&&res.ok){EMPLOYEES=res.employees||[];renderEmployees();renderDevices();closeEmpModal();resetEmpForm();showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal menyimpan data pegawai.",false);}}).withFailureHandler(function(err){b.disabled=false;showToast("Error: "+err.message,false);}).webSaveEmployee(payload);}',
    'function removeEmployee(nip){if(!confirm("Hapus data pegawai NIP "+nip+"? Riwayat presensi tetap tersimpan."))return;google.script.run.withSuccessHandler(function(res){if(res&&res.ok){EMPLOYEES=res.employees||[];renderEmployees();renderDevices();if(G("empOrigNip").value===nip)resetEmpForm();showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal menghapus pegawai.",false);}}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webDeleteEmployee({adminToken:ADMIN_TOKEN,nip:nip});}',
    'function useEmpBrowserGps(){if(!navigator.geolocation){showToast("Browser tidak mendukung Geolocation.",false);return;}navigator.geolocation.getCurrentPosition(function(pos){G("empLat").value=pos.coords.latitude.toFixed(6);G("empLng").value=pos.coords.longitude.toFixed(6);showToast("Koordinat GPS saat ini diisi ke form pegawai.",true);},function(err){showToast("Gagal mengambil GPS: "+err.message,false);},{enableHighAccuracy:true});}',
    'function copyGlobalLocationToEmp(){G("empOfficeName").value=GLOBAL_CFG.officeName||"";G("empRadius").value=GLOBAL_CFG.radiusMeters||100;G("empLat").value=GLOBAL_CFG.latitude!=null?GLOBAL_CFG.latitude:"";G("empLng").value=GLOBAL_CFG.longitude!=null?GLOBAL_CFG.longitude:"";showToast("Lokasi kantor utama disalin ke form pegawai.",true);}',
    'function previewEmpMap(){var la=G("empLat").value.trim(),lo=G("empLng").value.trim();if(!la||!lo){showToast("Isi latitude & longitude terlebih dahulu.",false);return;}window.open("https://maps.google.com/?q="+la+","+lo,"_blank");}',
    /* LAPORAN & CHARTS */
    'function renderCharts(s,recs){var ot=Number(s.onTimeCount||0),lt=Number(s.lateCount||0),ou=Number(s.outsideRadiusCount||0),tot=Math.max(ot+lt+ou,0);var dl=0;recs.forEach(function(r){if(r.attendanceStatus==="DINAS_LUAR")dl++;});var dTot=ot+lt+dl+ou;var dw=G("distChartWrap");if(dw){if(!dTot){dw.innerHTML="<div style=\\"text-align:center;color:var(--muted);font-size:12.5px;padding:24px 0\\">Belum ada data kehadiran pada rentang ini.</div>";}else{var r=54,circ=2*Math.PI*r,segs=[{lbl:"Tepat Waktu",val:ot,col:"#10B981"},{lbl:"Terlambat",val:lt,col:"#F59E0B"},{lbl:"Dinas Luar",val:dl,col:"#4F5AE8"},{lbl:"Luar Radius",val:ou,col:"#EF4444"}];var off=0,arcs="";segs.forEach(function(sg){if(!sg.val)return;var len=(sg.val/dTot)*circ;arcs+="<circle cx=\\"70\\" cy=\\"70\\" r=\\""+r+"\\" fill=\\"none\\" stroke=\\""+sg.col+"\\" stroke-width=\\"16\\" stroke-dasharray=\\""+len.toFixed(2)+" "+circ.toFixed(2)+"\\" stroke-dashoffset=\\""+(-off).toFixed(2)+"\\" transform=\\"rotate(-90 70 70)\\"/>";off+=len;});var leg=segs.map(function(sg){return "<div style=\\"display:flex;align-items:center;justify-content:space-between;gap:14px;font-size:12px;margin-bottom:6px\\"><span><i class=\\"leg-dot\\" style=\\"background:"+sg.col+"\\"></i>"+sg.lbl+"</span><b>"+sg.val+"</b></div>";}).join("");dw.innerHTML="<svg width=\\"140\\" height=\\"140\\" viewBox=\\"0 0 140 140\\"><circle cx=\\"70\\" cy=\\"70\\" r=\\""+r+"\\" fill=\\"none\\" stroke=\\"#EEF2F6\\" stroke-width=\\"16\\"/>"+arcs+"<text x=\\"70\\" y=\\"67\\" text-anchor=\\"middle\\" font-size=\\"22\\" font-weight=\\"800\\" fill=\\"#0F172A\\">"+tot+"</text><text x=\\"70\\" y=\\"84\\" text-anchor=\\"middle\\" font-size=\\"10\\" font-weight=\\"700\\" fill=\\"#64748B\\">TOTAL</text></svg><div style=\\"min-width:130px\\">"+leg+"</div>";}}var tw=G("trendChartWrap");if(tw){var byDay={};recs.forEach(function(r){var d=String(r.date||"").slice(0,10);if(!d)return;if(!byDay[d])byDay[d]={ok:0,lt:0,ot:0};if(r.attendanceStatus==="TEPAT_WAKTU")byDay[d].ok++;else if(r.attendanceStatus==="TERLAMBAT")byDay[d].lt++;else byDay[d].ot++;});var keys=Object.keys(byDay).sort().slice(-7);if(!keys.length){var flat="<svg viewBox=\\"0 0 460 155\\" style=\\"width:100%;height:155px\\"><line x1=\\"34\\" y1=\\"20\\" x2=\\"444\\" y2=\\"20\\" stroke=\\"#EDF1F7\\"/><line x1=\\"34\\" y1=\\"60\\" x2=\\"444\\" y2=\\"60\\" stroke=\\"#EDF1F7\\"/><line x1=\\"34\\" y1=\\"100\\" x2=\\"444\\" y2=\\"100\\" stroke=\\"#EDF1F7\\"/><line x1=\\"34\\" y1=\\"126\\" x2=\\"444\\" y2=\\"126\\" stroke=\\"#10B981\\" stroke-width=\\"2.2\\"/><text x=\\"24\\" y=\\"130\\" text-anchor=\\"end\\" font-size=\\"10\\" fill=\\"#94A3B8\\">0</text><text x=\\"240\\" y=\\"78\\" text-anchor=\\"middle\\" font-size=\\"11.5\\" fill=\\"#94A3B8\\" font-weight=\\"600\\">Belum ada catatan pada periode filter</text></svg>";tw.innerHTML=flat;}else{var mx=1;keys.forEach(function(k){mx=Math.max(mx,byDay[k].ok,byDay[k].lt,byDay[k].ot);});var W=460,H=155,px=38,py=16,pw=W-px-18,ph=H-py-32;var step=keys.length>1?pw/(keys.length-1):0;function mkLine(prop,col){var pts=[],dots="";keys.forEach(function(k,i){var x=keys.length>1?(px+i*step):(px+pw/2);var y=py+ph-(byDay[k][prop]/mx)*ph;pts.push(x.toFixed(1)+","+y.toFixed(1));dots+="<circle cx=\\""+x.toFixed(1)+"\\" cy=\\""+y.toFixed(1)+"\\" r=\\"3.5\\" fill=\\"#fff\\" stroke=\\""+col+"\\" stroke-width=\\"2\\"/>";});return (keys.length>1?"<polyline fill=\\"none\\" stroke=\\""+col+"\\" stroke-width=\\"2.4\\" stroke-linejoin=\\"round\\" points=\\""+pts.join(" ")+"\\"/>":"")+dots;}var xLbl="",grid="";for(var gi=0;gi<=3;gi++){var gy=py+(ph/3)*gi,gv=Math.round(mx-(mx/3)*gi);grid+="<line x1=\\""+px+"\\" y1=\\""+gy.toFixed(1)+"\\" x2=\\""+(W-18)+"\\" y2=\\""+gy.toFixed(1)+"\\" stroke=\\"#EDF1F7\\"/><text x=\\""+(px-8)+"\\" y=\\""+(gy+3.5).toFixed(1)+"\\" text-anchor=\\"end\\" font-size=\\"10\\" fill=\\"#94A3B8\\">"+gv+"</text>";}keys.forEach(function(k,i){var x=keys.length>1?(px+i*step):(px+pw/2);xLbl+="<text x=\\""+x.toFixed(1)+"\\" y=\\""+(H-8)+"\\" text-anchor=\\"middle\\" font-size=\\"10\\" fill=\\"#64748B\\">"+k.slice(5)+"</text>";});tw.innerHTML="<svg viewBox=\\"0 0 "+W+" "+H+"\\" style=\\"width:100%;height:155px\\">"+grid+mkLine("ot","#4F5AE8")+mkLine("lt","#F59E0B")+mkLine("ok","#10B981")+xLbl+"</svg>";}}}',
    'function loadReport(){var params={adminToken:ADMIN_TOKEN,startDate:G("fStart").value,endDate:G("fEnd").value,divisionFilter:G("fDiv").value,statusFilter:G("fStatus").value,searchQuery:G("fSearch").value};google.script.run.withSuccessHandler(function(res){if(!res||!res.ok){if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal memuat laporan",false);return;}renderReport(res.summary,res.records);}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webGetReport(params);}',
    'function renderReport(sum,recs){NEUTRAL_RECORDS=recs||[];var s=sum||{totalLogs:0,onTimeCount:0,lateCount:0,outsideRadiusCount:0};G("kTotal").textContent=s.totalLogs;G("kOnTime").textContent=s.onTimeCount;G("kLate").textContent=s.lateCount;G("kOut").textContent=s.outsideRadiusCount;G("reportCountLabel").textContent=NEUTRAL_RECORDS.length+" baris";renderCharts(s,NEUTRAL_RECORDS);var tbody=G("reportBody");if(!NEUTRAL_RECORDS.length){tbody.innerHTML="<tr><td colspan=\\"9\\" style=\\"text-align:center;padding:28px;color:var(--muted)\\">Tidak ada data presensi pegawai pada rentang filter ini.</td></tr>";return;}var html="";NEUTRAL_RECORDS.forEach(function(r){var isDL=r.attendanceStatus==="DINAS_LUAR",isSB=r.attendanceStatus==="SUBUH_BERKAH"||r.type==="SUBUH_BERKAH";var stClass=(r.attendanceStatus==="TEPAT_WAKTU"||isDL)?"b-ok":((r.attendanceStatus==="TERLAMBAT"||isSB)?"b-late":"b-navy");var radClass=r.insideRadius?"b-ok":"b-out";var radText=isDL?"Dinas Luar (Bebas Lokasi)":(Math.round(r.distanceMeters)+"m ("+(r.insideRadius?"Dalam":"Luar")+")");var selfieHtml=r.selfieUrl?"<a href=\\""+esc(r.selfieUrl)+"\\" target=\\"_blank\\"><img class=\\"selfie-thumb\\" src=\\""+esc(r.selfieUrl)+"\\" alt=\\"Selfie\\"></a>":"-";html+="<tr><td class=\\"mono\\">"+esc(r.date)+"</td><td class=\\"mono\\">"+esc(r.nip)+"</td><td><b>"+esc(r.nama)+"</b><br><span style=\\"color:var(--muted);font-size:11px\\">"+esc(r.jabatan)+" • "+esc(r.divisi)+"</span></td><td><span class=\\"badge "+(isSB?"b-late":"b-navy")+"\\">"+esc(r.type.replace("_"," "))+"</span></td><td class=\\"mono\\"><b>"+esc(r.time)+"</b></td><td><span class=\\"badge "+radClass+"\\">"+radText+"</span><div class=\\"mono\\" style=\\"font-size:10.5px;color:var(--muted);margin-top:2px\\">"+Number(r.latitude).toFixed(5)+", "+Number(r.longitude).toFixed(5)+"</div></td><td><span class=\\"badge "+stClass+"\\">"+esc(r.attendanceStatus.replace("_"," "))+"</span></td><td class=\\"selfie-col\\">"+selfieHtml+"</td><td>"+esc(r.note||"-")+"</td></tr>";});tbody.innerHTML=html;}',
    'function saveSettings(){var sbOn=Boolean(G("cfgSubuhEnabled")&&G("cfgSubuhEnabled").checked);var payload={adminToken:ADMIN_TOKEN,workStart:G("cfgWorkStart").value,workEnd:G("cfgWorkEnd").value,lateToleranceMinutes:Number(G("cfgTolerance").value||15),workDays:G("cfgWorkDays").value,subuhBerkahEnabled:sbOn?"YA":"TIDAK",subuhBerkahStart:G("cfgSubuhStart")?G("cfgSubuhStart").value:"04:30",subuhBerkahEnd:G("cfgSubuhEnd")?G("cfgSubuhEnd").value:"06:00",subuhBerkahNote:G("cfgSubuhNote")?G("cfgSubuhNote").value.trim():"",officeName:G("cfgOfficeName").value.trim()||"Kantor Satpol PP Prov. Sulteng",radiusMeters:Number(G("cfgRadius").value||100),latitude:Number(G("cfgLat").value||0),longitude:Number(G("cfgLng").value||0)};google.script.run.withSuccessHandler(function(res){if(res&&res.ok){applyConfigToUi(res.config);showToast(res.message,true);}else{if(res&&res.requiresAuth)return handleSessionExpired();showToast((res&&res.message)||"Gagal menyimpan.",false);}}).withFailureHandler(function(err){showToast("Error: "+err.message,false);}).webSaveSettings(payload);}',
    'function useBrowserGps(){if(!navigator.geolocation){showToast("Browser tidak mendukung Geolocation.",false);return;}navigator.geolocation.getCurrentPosition(function(pos){G("cfgLat").value=pos.coords.latitude.toFixed(6);G("cfgLng").value=pos.coords.longitude.toFixed(6);showToast("Koordinat GPS browser diisi. Klik Simpan Lokasi untuk menerapkan.",true);},function(err){showToast("Gagal mengambil GPS: "+err.message,false);},{enableHighAccuracy:true});}',
    'function openGoogleMapsPreview(){window.open("https://maps.google.com/?q="+G("cfgLat").value+","+G("cfgLng").value,"_blank");}',
    'function printReport(){var sDate=G("fStart").value,eDate=G("fEnd").value;G("printTitle").textContent="LAPORAN KEHADIRAN PEGAWAI";G("printMeta").textContent="Periode: "+sDate+" s/d "+eDate+" | Dicetak: "+new Date().toLocaleString("id-ID");window.print();}',
    'function exportCsv(){if(!NEUTRAL_RECORDS.length){showToast("Tidak ada data untuk diekspor.",false);return;}var header=["Tanggal","NIP","Nama_Pegawai","Jabatan","Unit","Tipe","Waktu","Latitude","Longitude","Jarak_Meter","Status_Radius","Status_Kehadiran","Selfie_URL","Catatan"],rows=[header.join(",")];NEUTRAL_RECORDS.forEach(function(r){rows.push([r.date,r.nip,r.nama,r.jabatan,r.divisi,r.type,r.time,r.latitude,r.longitude,r.distanceMeters,r.insideRadius?"DALAM_RADIUS":"LUAR_RADIUS",r.attendanceStatus,r.selfieUrl,r.note].map(function(v){return "\\""+String(v||"").replace(/"/g,"\\"\\"")+"\\"";}).join(","));});var a=document.createElement("a");a.href=URL.createObjectURL(new Blob([rows.join("\\n")],{type:"text/csv;charset=utf-8;"}));a.download="laporan_presensi_satpolpp_"+G("fStart").value+".csv";a.click();}',
    'function showToast(msg,ok){var el=G("toast");el.textContent=msg;el.className="toast "+(ok?"ok":"err");el.style.display="block";setTimeout(function(){el.style.display="none";},5000);}',
    'function esc(s){return String(s||"").replace(/&/g,"&amp;").replace(/</g,"&lt;").replace(/>/g,"&gt;").replace(/"/g,"&quot;");}',
    '</script></body></html>'
  ].join('');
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
    '<meta name="theme-color" content="#0F315C">',
    '<meta name="apple-mobile-web-app-capable" content="yes">',
    '<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">',
    '<meta name="apple-mobile-web-app-title" content="B-INTEG">',
    '<title>B-INTEG • Satpol PP Prov. Sulteng</title>',
    '<link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@500;700&family=Plus+Jakarta+Sans:wght@400;600;700;800&display=swap" rel="stylesheet">',
    '<style>',
    ':root{--nv:#0F315C;--nm:#1A4B84;--nd:#081D38;--nc:#DCE8F6;--gd:#EAB308;--em:#10B981;--am:#F59E0B;--bg:#F3F6FA;--cd:#fff;--tx:#0F172A;--mu:#64748B;--bd:#E2E8F0;--sb:env(safe-area-inset-bottom,0px);--st:env(safe-area-inset-top,0px)}',
    '*{box-sizing:border-box;margin:0;padding:0;-webkit-tap-highlight-color:transparent}',
    'body{font-family:"Plus Jakarta Sans",-apple-system,sans-serif;background:var(--bg);color:var(--tx);padding-top:var(--st);padding-bottom:calc(74px + var(--sb))}',
    '.mono{font-family:"JetBrains Mono",monospace}.wrap{max-width:540px;margin:0 auto;padding:14px 16px}',
    '.view{display:none;flex-direction:column;gap:12px}.view.active{display:flex}',
    '.topbar{display:flex;align-items:center;gap:12px}.logo{width:44px;height:44px;border-radius:12px;background:#fff;border:1.5px solid var(--gd);display:flex;align-items:center;justify-content:center;overflow:hidden;padding:3px;flex-shrink:0;box-shadow:0 4px 10px rgba(15,49,92,.14)}.logo img{width:100%;height:100%;object-fit:contain;display:block}',
    '.card{background:var(--cd);border:1px solid var(--bd);border-radius:18px;padding:14px}',
    '.hero{border-radius:22px;padding:16px;color:#fff;background:radial-gradient(circle at 88% 12%,rgba(234,179,8,.16),transparent 46%),linear-gradient(175deg,var(--nm),var(--nv) 55%,var(--nd));display:flex;flex-direction:column;gap:12px;box-shadow:0 10px 24px rgba(8,29,56,.22)}',
    '.geo-box{background:rgba(255,255,255,.11);border:1px solid rgba(255,255,255,.18);border-radius:14px;padding:11px;cursor:pointer}',
    '.arc{width:146px;height:112px;margin:0 auto;position:relative;display:flex;align-items:center;justify-content:center;text-align:center}',
    '.slots{display:grid;grid-template-columns:repeat(3,1fr);gap:6px;background:rgba(255,255,255,.09);padding:10px 8px;border-radius:14px;text-align:center;font-size:11px}',
    '.btn{width:100%;min-height:48px;border:none;border-radius:14px;font-family:inherit;font-weight:700;font-size:14px;cursor:pointer;display:flex;align-items:center;justify-content:center;gap:8px}',
    '.btn:disabled{opacity:.65;cursor:not-allowed}.btn-nv{background:var(--nv);color:#fff}.btn-em{background:var(--em);color:#fff}.btn-gd{background:var(--gd);color:var(--nd)}.btn-ol{background:#fff;color:var(--nv);border:1px solid var(--bd)}',
    '.field{margin-bottom:10px}.field label{display:block;font-size:11.5px;font-weight:700;color:var(--mu);margin-bottom:4px}.field input{width:100%;min-height:44px;border:1px solid #CBD5E1;border-radius:12px;padding:10px 12px;font-size:14px;font-family:inherit}',
    '.nav{position:fixed;left:0;right:0;bottom:0;background:#fff;border-top:1px solid var(--bd);padding:6px 8px calc(6px + var(--sb));z-index:20}.nav-in{max-width:540px;margin:0 auto;display:grid;grid-template-columns:repeat(3,1fr);gap:4px}',
    '.nav button{border:none;background:transparent;color:var(--mu);font-family:inherit;font-size:11.5px;font-weight:700;padding:8px 4px;border-radius:12px;cursor:pointer}.nav button.active{background:var(--nc);color:var(--nv)}',
    '.pill{padding:3px 8px;border-radius:99px;font-size:10.5px;font-weight:800}.ok{background:#D1FAE5;color:#065F46}.warn{background:#FEF3C7;color:#92400E}.nv{background:var(--nc);color:var(--nv)}',
    '.toast{position:fixed;left:50%;bottom:calc(80px + var(--sb));transform:translateX(-50%);background:#0F172A;color:#fff;padding:10px 16px;border-radius:12px;font-size:12.5px;font-weight:600;display:none;z-index:90;max-width:92%}',
    '.modal{position:fixed;inset:0;background:rgba(8,29,56,.94);color:#fff;z-index:60;display:none;flex-direction:column;padding:16px;gap:12px}.modal.show{display:flex}',
    '.preview{flex:1;border-radius:20px;overflow:hidden;background:#0A1526;border:2px solid var(--gd);display:flex;align-items:center;justify-content:center}.preview img{width:100%;height:100%;object-fit:cover}',
    '.login-ov{position:fixed;inset:0;z-index:80;display:flex;align-items:center;justify-content:center;padding:20px;background:radial-gradient(circle at 86% 12%,rgba(234,179,8,.18),transparent 42%),linear-gradient(165deg,var(--nm),var(--nv) 55%,var(--nd))}',
    '.login-box{width:100%;max-width:400px;background:#fff;border-radius:24px;padding:26px 22px;box-shadow:0 24px 60px rgba(4,16,33,.4)}',
    '.err-box{display:none;background:#FEE2E2;color:#991B1B;border:1px solid #FECACA;border-radius:12px;padding:10px 12px;font-size:12px;font-weight:700;margin-bottom:12px}',
    '.dev-chip{display:flex;align-items:center;gap:8px;background:#F1F5F9;border:1px solid var(--bd);border-radius:12px;padding:9px 11px;font-size:11.5px;color:var(--tx);margin-bottom:12px}',
    '.btn-out{background:#FEF2F2;color:#B91C1C;border:1px solid #FECACA}',
    '</style></head><body>',
    '<div id="loginView" class="login-ov"><div class="login-box">',
    '<div style="display:flex;align-items:center;gap:12px;margin-bottom:18px"><div class="logo" style="width:52px;height:52px;border-width:2px"><img src="' + SATPOL_LOGO_DATA_URI_ + '" alt="Logo Satpol PP"></div><div><div style="font-size:10px;font-weight:800;color:var(--mu);letter-spacing:.6px">SATPOL PP PROV. SULTENG</div><div style="font-size:21px;font-weight:800;color:var(--nv);line-height:1.1">B-INTEG</div><div style="font-size:9.5px;font-weight:800;color:#B45309;letter-spacing:.6px">#BERANI • BERINTEGRITAS</div></div></div>',
    '<div style="font-size:16px;font-weight:800;margin-bottom:14px">Login Pegawai</div>',
    '<div id="lErr" class="err-box"></div>',
    '<div class="field"><label>NIP Pegawai</label><input id="lNip" inputmode="numeric" placeholder="Contoh: 198501012010011001"></div>',
    '<button id="lBtn" class="btn btn-nv" onclick="doLogin()">Masuk dengan NIP</button>',
    '</div></div>',
    '<div id="appWrap" class="wrap" style="display:none">',
    '<section id="v-beranda" class="view active">',
    '<div class="topbar"><div class="logo"><img src="' + SATPOL_LOGO_DATA_URI_ + '" alt="Logo Satpol PP"></div><div style="flex:1"><div style="font-size:10px;font-weight:700;color:var(--mu)">SATPOL PP SULTENG</div><div style="font-size:17px;font-weight:800">B-INTEG</div><div style="font-size:9.5px;font-weight:800;color:var(--nv);letter-spacing:.6px">#BERANI • BERINTEGRITAS</div></div><button class="pill warn" style="border:none;cursor:pointer;min-height:36px;padding:6px 12px" onclick="doLogout()">Keluar</button></div>',
    '<div class="card" style="display:flex;align-items:center;gap:12px"><div id="pAv" style="width:46px;height:46px;border-radius:12px;background:var(--nc);color:var(--nv);display:flex;align-items:center;justify-content:center;font-weight:800">PE</div><div style="flex:1;min-width:0"><div id="pNm" style="font-weight:800;font-size:15px">Pegawai Satpol PP</div><div id="pNp" class="mono" style="font-size:11.5px;color:var(--mu)">NIP. -</div><div id="pDv" style="font-size:11px;color:var(--mu)">Satpol PP Prov. Sulteng</div><div id="pDevBadge" style="font-size:10.5px;color:#059669;font-weight:700;margin-top:2px"></div></div></div>',
    '<div class="hero">',
    '<div style="display:flex;justify-content:space-between;align-items:center"><span id="dStat" style="font-size:10.5px;font-weight:800;background:rgba(255,255,255,.15);padding:5px 10px;border-radius:99px">SIAP DINAS</span><span id="clk" class="mono" style="font-weight:700;font-size:14px">--:--:-- WITA</span></div>',
    '<div style="display:flex;justify-content:space-between;align-items:center;gap:8px"><div style="min-width:0"><div class="mono" style="font-weight:700;font-size:17px;letter-spacing:.3px;white-space:nowrap"><span id="shf">08:00 – 16:00</span> <span style="font-size:10.5px;opacity:.68;font-family:inherit;font-weight:600">WITA</span></div><div style="font-size:10px;font-weight:800;color:var(--gd);letter-spacing:.75px;margin-top:2px">#BERANI • BERINTEGRITAS</div></div><span id="dt" style="font-size:10.5px;background:rgba(255,255,255,.12);border:1px solid rgba(255,255,255,.15);padding:4px 9px;border-radius:8px;white-space:nowrap">-- ---</span></div>',
    '<div class="geo-box" onclick="scanGps()"><div id="ofc" style="font-weight:800;font-size:12px">KANTOR SATPOL PP PROV. SULTENG</div><div id="radInfo" style="font-size:10.5px;opacity:.8">Radius 100m • Ketuk segarkan GPS</div><div id="gpsTxt" style="font-size:11px;font-weight:700;color:var(--gd);margin-top:2px">Memindai lokasi GPS...</div></div>',
    '<div class="arc"><svg width="146" height="112" viewBox="0 0 152 120"><path d="M24.9 97 A59 59 0 1 1 127.1 97" fill="none" stroke="rgba(255,255,255,.16)" stroke-width="9" stroke-linecap="round"/><path id="arcP" d="M24.9 97 A59 59 0 1 1 127.1 97" fill="none" stroke="#EAB308" stroke-width="9" stroke-linecap="round" stroke-dasharray="247.1" stroke-dashoffset="247.1"/></svg><div style="position:absolute;inset:0;padding-top:14px;display:flex;flex-direction:column;align-items:center;justify-content:center"><span style="font-size:9.5px;color:var(--gd);font-weight:800;letter-spacing:.8px">KEHADIRAN</span><b id="pct" class="mono" style="font-size:29px">0%</b><span style="font-size:9.5px;opacity:.8">BULAN INI</span></div></div>',
    '<div class="slots"><div><div style="opacity:.8">Masuk</div><b id="tIn" class="mono" style="font-size:14px">--:--</b></div><div><div style="opacity:.8">Pulang</div><b id="tOut" class="mono" style="font-size:14px">--:--</b></div><div><div style="opacity:.8">Jarak GPS</div><b id="tDst" class="mono" style="font-size:14px">--</b></div></div>',
    '<div style="border-top:1px solid rgba(255,255,255,.14);padding-top:9px;display:flex;justify-content:space-between;font-size:11.5px"><span style="opacity:.8">Rekap Bulan Ini</span><b id="rFoot" style="color:var(--gd)">0% (0/1 hari)</b></div>',
    '</div>',
    '<button id="ctaBtn" class="btn btn-nv" onclick="openModal()">Check-In Masuk (Selfie &amp; GPS)</button>',
    '<div class="card" style="font-size:11.5px;color:var(--mu);line-height:1.45"><b style="color:var(--nv)">Pintasan iPhone:</b> Di Safari ketuk <b>Bagikan</b> &#8593; lalu <b>Tambah ke Layar Utama</b>.</div>',
    '</section>',
    '<section id="v-riwayat" class="view"><div style="font-size:18px;font-weight:800">Riwayat Presensi</div><div id="histList" style="display:flex;flex-direction:column;gap:10px"></div></section>',
    '<section id="v-pengaturan" class="view"><div style="font-size:18px;font-weight:800">Profil &amp; Perangkat</div>',
    '<div class="card"><div id="pSumBox" style="padding:11px 12px;border-radius:11px;background:#F3F6FA;border:1px solid #E2E8F0;font-size:12px;line-height:1.5;margin-bottom:10px"></div>',
    '<button id="pullBtn" class="btn btn-nv" onclick="loadCfg(true)">Perbarui Data dari Dashboard</button></div>',
    '<div class="card"><div style="font-size:12px;font-weight:800;color:var(--nv);margin-bottom:6px">Informasi Perangkat Terdaftar</div>',
    '<div id="pDevDetail" style="font-size:12px;color:var(--tx);line-height:1.5;margin-bottom:10px"></div>',
    '<div style="font-size:11px;color:var(--mu);margin-bottom:12px">Setiap NIP hanya dapat login di 1 perangkat (HP). Jika ganti HP, hubungi Admin untuk Reset Perangkat di Dashboard.</div>',
    '<button class="btn btn-out" onclick="doLogout()">Keluar (Logout)</button></div>',
    '</section></div>',
    '<nav id="bNav" class="nav" style="display:none"><div class="nav-in"><button class="active" data-v="beranda" onclick="go(\'beranda\')">Beranda</button><button data-v="riwayat" onclick="go(\'riwayat\')">Riwayat</button><button data-v="pengaturan" onclick="go(\'pengaturan\')">Profil</button></div></nav>',
    '<div id="selfieMod" class="modal">',
    '<div style="display:flex;justify-content:space-between;align-items:center"><b id="mTitle" style="font-size:16px">Verifikasi Selfie &amp; GPS</b><button class="btn-ol" style="padding:8px 14px;border-radius:10px;border:none;font-weight:700" onclick="closeModal()">Tutup</button></div>',
    '<div id="mGps" style="font-size:12px;background:rgba(255,255,255,.14);padding:10px 12px;border-radius:11px">Memindai GPS...</div>',
    '<div class="preview"><img id="mImg" style="display:none"><span id="mPh" style="font-size:13px;opacity:.8;padding:20px;text-align:center">Ketuk Ambil Foto Selfie untuk membuka kamera depan HP</span></div>',
    '<input type="file" id="camInput" accept="image/*" capture="user" style="display:none" onchange="onCamFile(event)">',
    '<input id="mNote" placeholder="Catatan opsional" style="min-height:46px;border-radius:11px;border:1px solid rgba(255,255,255,.35);background:rgba(255,255,255,.1);color:#fff;padding:10px 12px;font-family:inherit">',
    '<button class="btn btn-gd" onclick="document.getElementById(\'camInput\').click()">Ambil Foto Selfie</button>',
    '<button id="mSend" class="btn btn-em" disabled onclick="sendAbsen()">Kirim Presensi ke Sheets</button>',
    '</div>',
    '<div id="toast" class="toast"></div>',
    '<script>',
    'var KEY="absenku_gas_peg_v1",LOG_KEY="b_integ_gas_logged_in",DEV_KEY="b_integ_gas_dev_id",API_KEY="",NEEDS_AUTH=' + (needsAuth ? 'true' : 'false') + ',G=function(i){return document.getElementById(i)};',
    'var prof=JSON.parse(localStorage.getItem(KEY)||"{}");if(!prof.nip)prof={nip:"",nama:"Pegawai Satpol PP",jabatan:"Polisi Pamong Praja",divisi:"Satpol PP Prov. Sulteng"};',
    'var cfg={officeName:"Kantor Satpol PP Prov. Sulteng",latitude:-0.897553,longitude:119.878073,radiusMeters:100,workStart:"08:00",workEnd:"16:00",lateToleranceMinutes:15,workDays:"Senin - Jumat",deviceBound:false,deviceInfo:"",deviceBoundAt:"",isHoliday:false,holidayName:"",holidayType:"",isWeekendHoliday:false,weekendHolidayEnabled:true,holidays:null};',
    'var DEF_HOL_2027=[["2027-01-01","Tahun Baru 2027 Masehi"],["2027-01-05","Isra Mikraj Nabi Muhammad SAW 1448 Hijriah"],["2027-02-05","Cuti Bersama Tahun Baru Imlek 2578 Kongzili"],["2027-02-06","Tahun Baru Imlek 2578 Kongzili"],["2027-03-08","Hari Suci Nyepi (Tahun Baru Saka 1949)"],["2027-03-09","Cuti Bersama Hari Raya Idul Fitri 1448 H"],["2027-03-10","Hari Raya Idul Fitri 1448 Hijriah"],["2027-03-11","Hari Raya Idul Fitri 1448 Hijriah"],["2027-03-12","Cuti Bersama Hari Raya Idul Fitri 1448 H"],["2027-03-15","Cuti Bersama Hari Raya Idul Fitri 1448 H"],["2027-03-25","Cuti Bersama Wafat Yesus Kristus"],["2027-03-26","Wafat Yesus Kristus"],["2027-03-28","Kebangkitan Yesus Kristus (Paskah)"],["2027-05-01","Hari Buruh Internasional"],["2027-05-06","Kenaikan Yesus Kristus"],["2027-05-17","Hari Raya Idul Adha 1448 Hijriah"],["2027-05-18","Cuti Bersama Hari Raya Idul Adha 1448 H"],["2027-05-19","Cuti Bersama Hari Raya Waisak 2571 BE"],["2027-05-20","Hari Raya Waisak 2571 BE"],["2027-06-01","Hari Lahir Pancasila"],["2027-06-06","Tahun Baru Islam 1 Muharam 1449 Hijriah"],["2027-08-15","Maulid Nabi Muhammad SAW 1449 Hijriah"],["2027-08-17","Hari Proklamasi Kemerdekaan RI"],["2027-12-24","Cuti Bersama Hari Raya Natal"],["2027-12-25","Hari Raya Natal"],["2027-12-26","Isra Mikraj Nabi Muhammad SAW 1449 Hijriah"]];',
    'function getHolToday(){var td=localDate(),wkOn=(cfg.weekendHolidayEnabled!==false);if(Array.isArray(cfg.holidays)){for(var i=0;i<cfg.holidays.length;i++){var h=cfg.holidays[i];if((h.status||"AKTIF")==="AKTIF"&&h.tanggal===td)return {isHoliday:true,holidayName:h.nama||"Hari Libur"};}}else{for(var j=0;j<DEF_HOL_2027.length;j++){if(DEF_HOL_2027[j][0]===td)return {isHoliday:true,holidayName:DEF_HOL_2027[j][1]};}}if(wkOn){var dw=new Date().getDay();if(dw===0||dw===6)return {isHoliday:true,holidayName:"Hari Libur Akhir Pekan ("+(dw===6?"Sabtu":"Minggu")+")"};}return {isHoliday:false,holidayName:""};}',
    'var gps=null,dist=0,inside=false,recs=[],aType="MASUK",photoB64="",DEV_ID="",DEV_INFO="";',
    'function getOrCreateDevId(){var id="";try{id=localStorage.getItem(DEV_KEY)||"";}catch(e){}if(!id){id="gas_"+Math.random().toString(36).slice(2,10)+Date.now().toString(36)+Math.random().toString(36).slice(2,8);try{localStorage.setItem(DEV_KEY,id);}catch(e){}}return id;}',
    'function detectDevInfo(){var ua=navigator.userAgent||"";var m=ua.match(/iPhone|iPad/i);if(m){var iv=ua.match(/OS ([0-9_]+)/);return m[0]+(iv?" (iOS "+iv[1].replace(/_/g,".")+")":"");}if(/Android/i.test(ua)){var av=ua.match(/Android ([0-9.]+)/);var mdl=ua.match(/Android [0-9.]+; ([^;\\)]+)/);return (mdl?mdl[1].trim():"Android")+(av?" (Android "+av[1]+")":"");}return "Browser "+((ua.indexOf("Edg")>-1)?"Edge":(ua.indexOf("Chrome")>-1)?"Chrome":(ua.indexOf("Safari")>-1)?"Safari":(ua.indexOf("Firefox")>-1)?"Firefox":"Web");}',
    'window.addEventListener("DOMContentLoaded",function(){DEV_ID=getOrCreateDevId();DEV_INFO=detectDevInfo();if(G("lDevInfo"))G("lDevInfo").textContent=DEV_INFO;if(prof.nip)G("lNip").value=prof.nip;if(NEEDS_AUTH){API_KEY=prompt("API Secret:")||"";}setInterval(tick,1000);tick();var logged=false;try{logged=localStorage.getItem(LOG_KEY)==="1"&&Boolean(prof.nip);}catch(e){}if(logged){showApp();applyCfgUi();scanGps();loadCfg(false);}else{showLogin("");}});',
    'function showLogin(errMsg){G("appWrap").style.display="none";G("bNav").style.display="none";G("loginView").style.display="flex";var e=G("lErr");if(errMsg){e.textContent=errMsg;e.style.display="block";}else{e.style.display="none";}}',
    'function showApp(){G("loginView").style.display="none";G("appWrap").style.display="block";G("bNav").style.display="block";renderProf();}',
    'function doLogin(){var n=(G("lNip").value||"").trim();if(!n){showLogin("Masukkan NIP pegawai terlebih dahulu.");return;}var b=G("lBtn");b.disabled=true;b.textContent="Memverifikasi NIP & Perangkat...";G("lErr").style.display="none";google.script.run.withSuccessHandler(function(res){b.disabled=false;b.textContent="Masuk dengan NIP";if(!res||!res.ok){showLogin((res&&res.message)||"Login gagal.");return;}cfg=res.officeConfig||cfg;cfg.workStart=fmtHM(cfg.workStart,"08:00");cfg.workEnd=fmtHM(cfg.workEnd,"16:00");prof.nip=String(cfg.employeeNip||n).trim();prof.nama=cfg.employeeFound&&cfg.employeeNama?String(cfg.employeeNama).trim():(prof.nama||"Pegawai Satpol PP");prof.jabatan=cfg.employeeFound&&cfg.employeeJabatan?String(cfg.employeeJabatan).trim():(prof.jabatan||"Polisi Pamong Praja");prof.divisi=cfg.employeeFound&&cfg.employeeDivisi?String(cfg.employeeDivisi).trim():(prof.divisi||"Satpol PP Prov. Sulteng");try{localStorage.setItem(KEY,JSON.stringify(prof));localStorage.setItem(LOG_KEY,"1");}catch(e){}showApp();applyCfgUi();scanGps();loadHist();msg(res.message||"Login berhasil.");}).withFailureHandler(function(err){b.disabled=false;b.textContent="Masuk dengan NIP";showLogin("Error: "+err.message);}).webPegawaiLogin({apiKey:API_KEY,nip:n,deviceId:DEV_ID,deviceInfo:DEV_INFO});}',
    'function doLogout(silent){if(!silent&&!confirm("Keluar dari sesi login NIP "+prof.nip+"?"))return;try{localStorage.removeItem(LOG_KEY);}catch(e){}recs=[];closeModal();showLogin("");}',
    'function handleMismatch(m){try{localStorage.removeItem(LOG_KEY);}catch(e){}recs=[];closeModal();showLogin(m||"NIP ini sudah terdaftar di perangkat lain.");}',
    'function tick(){var d=new Date(),ms=["Jan","Feb","Mar","Apr","Mei","Jun","Jul","Agu","Sep","Okt","Nov","Des"];if(G("clk"))G("clk").textContent=d.toTimeString().slice(0,8)+" WITA";if(G("dt"))G("dt").textContent=d.getDate()+" "+ms[d.getMonth()]+" "+d.getFullYear();}',
    'function go(v){document.querySelectorAll(".view").forEach(function(e){e.classList.remove("active")});document.querySelectorAll(".nav button").forEach(function(b){b.classList.remove("active")});G("v-"+v).classList.add("active");document.querySelector(".nav button[data-v="+v+"]").classList.add("active");if(v==="riwayat")loadHist();}',
    'function renderProf(){G("pAv").textContent=(prof.nama||"PE").slice(0,2).toUpperCase();G("pNm").textContent=prof.nama;G("pNp").textContent="NIP. "+(prof.nip||"-");G("pDv").textContent=(prof.jabatan||"-")+" • "+(prof.divisi||"-");var di=cfg.deviceInfo||DEV_INFO||"-";if(G("pDevBadge"))G("pDevBadge").textContent="HP: "+di;if(G("pDevDetail"))G("pDevDetail").innerHTML="<b>"+esc(di)+"</b>"+(cfg.deviceBoundAt?"<div class=\\"mono\\" style=\\"font-size:11px;color:var(--mu)\\">Terdaftar: "+esc(cfg.deviceBoundAt)+"</div>":"");var sb=G("pSumBox");if(sb){sb.innerHTML="<div style=\\"font-size:10.5px;font-weight:700;color:var(--mu);text-transform:uppercase\\">Profil Terdaftar (Dari Dashboard)</div><div style=\\"font-weight:800;color:var(--nv)\\">"+esc(prof.nama||"-")+"</div><div class=\\"mono\\" style=\\"font-size:11px;color:var(--mu)\\">NIP. "+esc(prof.nip||"-")+"</div><div style=\\"font-size:11.5px;margin-top:2px\\">"+esc(prof.jabatan||"-")+" • "+esc(prof.divisi||"-")+"</div>";}}',
    'function applyCfgUi(){renderProf();var hol=getHolToday();G("ofc").textContent=hol.isHoliday?"SELAMAT BERLIBUR":(cfg.isOnLeave?"SEDANG CUTI":(cfg.allowAnyLocation?"DINAS LUAR • BEBAS LOKASI":cfg.officeName.toUpperCase()));G("shf").textContent=cfg.workStart+" – "+cfg.workEnd;G("radInfo").textContent=hol.isHoliday?(hol.holidayName||"Hari Libur"):(cfg.isOnLeave?("Periode "+cfg.assignmentStart+" s/d "+cfg.assignmentEnd+(cfg.assignmentNote?" • "+cfg.assignmentNote:"")):(cfg.allowAnyLocation?("Dinas Luar"+(cfg.assignmentNote?" • "+cfg.assignmentNote:"")+" • Bebas lokasi GPS"):("Radius "+cfg.radiusMeters+"m"+(cfg.isCustomLocation?" • Lokasi Khusus":"")+" • Ketuk segarkan GPS")));if(hol.isHoliday){G("dStat").textContent="LIBUR";G("gpsTxt").textContent="Presensi tidak diperlukan hari ini";G("gpsTxt").style.color="#FDE68A";G("ctaBtn").disabled=true;G("ctaBtn").textContent="Presensi Diliburkan";G("ctaBtn").className="btn btn-gd";}else if(gps)calcDist();else if(cfg.isOnLeave){G("ctaBtn").disabled=true;G("ctaBtn").textContent="Sedang Cuti (Tidak Perlu Absen)";}}',
    'function fmtHM(v,fb){var m=String(v||"").match(/\\b(\\d{1,2})[:.](\\d{2})\\b/);if(!m)return fb;return String(Number(m[1])).padStart(2,"0")+":"+m[2];}',
    'function loadCfg(showResult){var b=G("pullBtn");if(showResult&&b){b.disabled=true;b.textContent="Memperbarui...";};google.script.run.withSuccessHandler(function(res){if(b){b.disabled=false;b.textContent="Perbarui Data dari Dashboard";}if(res&&res.deviceMismatch){handleMismatch(res.message);return;}if(res&&res.ok&&res.officeConfig){cfg=res.officeConfig;cfg.workStart=fmtHM(cfg.workStart,"08:00");cfg.workEnd=fmtHM(cfg.workEnd,"16:00");if(cfg.employeeFound){prof.nip=String(cfg.employeeNip||prof.nip).trim();if(cfg.employeeNama)prof.nama=String(cfg.employeeNama).trim();if(cfg.employeeJabatan)prof.jabatan=String(cfg.employeeJabatan).trim();if(cfg.employeeDivisi)prof.divisi=String(cfg.employeeDivisi).trim();try{localStorage.setItem(KEY,JSON.stringify(prof));}catch(e){}}if(showResult)msg(cfg.employeeFound?("Data pegawai "+prof.nama+" diperbarui."):"Jadwal kantor diperbarui.");applyCfgUi();}loadHist();}).withFailureHandler(function(){if(b){b.disabled=false;b.textContent="Perbarui Data dari Dashboard";}if(showResult)msg("Gagal memperbarui data pegawai.");}).webGetPegawaiConfig(API_KEY,prof.nip,DEV_ID,DEV_INFO);}',
    'function loadHist(){google.script.run.withSuccessHandler(function(res){if(res&&res.deviceMismatch){handleMismatch(res.message);return;}if(res&&res.ok){recs=res.records||[];renderHist();}}).webGetPegawaiHistory({apiKey:API_KEY,nip:prof.nip,deviceId:DEV_ID,deviceInfo:DEV_INFO});}',
    'function localDate(){var d=new Date();return d.getFullYear()+"-"+String(d.getMonth()+1).padStart(2,"0")+"-"+String(d.getDate()).padStart(2,"0");}',
    'function todayDone(){var td=localDate(),ti=false,to=false;recs.forEach(function(r){if(r.date===td&&r.type==="MASUK")ti=true;if(r.date===td&&r.type==="PULANG")to=true;});return ti&&to;}',
    'function renderHist(){var td=localDate(),hol=getHolToday(),tIn=null,tOut=null;recs.forEach(function(r){if(r.date===td&&r.type==="MASUK"&&!tIn)tIn=r;if(r.date===td&&r.type==="PULANG"&&!tOut)tOut=r;});G("tIn").textContent=tIn?tIn.time.slice(0,5):"--:--";G("tOut").textContent=tOut?tOut.time.slice(0,5):"--:--";G("dStat").textContent=hol.isHoliday?"LIBUR":(cfg.isOnLeave?"CUTI":(cfg.allowAnyLocation?"DINAS LUAR":(tIn&&tOut?"SELESAI":tIn?"BERTUGAS":"SIAP DINAS")));aType=tIn?"PULANG":"MASUK";var btn=G("ctaBtn");if(hol.isHoliday){btn.textContent="Presensi Diliburkan";btn.disabled=true;btn.className="btn btn-gd";}else if(cfg.isOnLeave){btn.textContent="Sedang Cuti (Tidak Perlu Absen)";btn.disabled=true;btn.className="btn btn-nv";}else if(tIn&&tOut){btn.textContent="Presensi Hari Ini Selesai";btn.disabled=true;btn.className="btn btn-em";}else{btn.textContent=tIn?"Check-Out Pulang (Selfie & GPS)":"Check-In Masuk (Selfie & GPS)";btn.className="btn "+(tIn?"btn-em":"btn-nv");if(gps)btn.disabled=!(inside||cfg.allowAnyLocation);}var mp=td.slice(0,7),days={};recs.forEach(function(r){if(r.date.indexOf(mp)===0&&r.type==="MASUK")days[r.date]=1;});var dc=Object.keys(days).length,now=new Date(),wd=0;for(var k=1;k<=now.getDate();k++){var dw=new Date(now.getFullYear(),now.getMonth(),k).getDay();if(dw!==0&&dw!==6)wd++;}wd=Math.max(1,wd);var p=Math.min(100,Math.round(dc*100/wd));G("pct").textContent=p+"%";G("arcP").style.strokeDashoffset=String(247.1-(p/100)*247.1);G("rFoot").textContent=p+"% ("+dc+"/"+wd+" hari)";var el=G("histList");if(!recs.length){el.innerHTML="<div class=\\"card\\" style=\\"text-align:center;color:var(--mu)\\">Belum ada riwayat presensi.</div>";return;}el.innerHTML=recs.map(function(r){var cls=(r.attendanceStatus==="TEPAT_WAKTU"||r.attendanceStatus==="DINAS_LUAR")?"ok":(r.attendanceStatus==="TERLAMBAT"?"warn":"nv");return "<div class=\\"card\\"><div style=\\"display:flex;justify-content:space-between;margin-bottom:4px\\"><span class=\\"pill nv\\">"+esc(r.type)+"</span><span class=\\"pill "+cls+"\\">"+esc(r.attendanceStatus.replace("_"," "))+"</span></div><div class=\\"mono\\" style=\\"font-weight:700;font-size:13px\\">"+esc(r.date)+" • "+esc(r.time)+"</div><div style=\\"font-size:11.5px;color:var(--mu)\\">"+Math.round(r.distanceMeters||0)+"m ("+(r.attendanceStatus==="DINAS_LUAR"?"Dinas Luar":(r.insideRadius?"Dalam":"Luar"))+")</div></div>";}).join("");}',
    'function hav(a,b,c,d){var R=6371000,r=Math.PI/180,dL=(c-a)*r,dN=(d-b)*r,x=Math.sin(dL/2)*Math.sin(dL/2)+Math.cos(a*r)*Math.cos(c*r)*Math.sin(dN/2)*Math.sin(dN/2);return R*2*Math.atan2(Math.sqrt(x),Math.sqrt(1-x));}',
    'function calcDist(){var hol=getHolToday();dist=hav(gps.latitude,gps.longitude,Number(cfg.latitude),Number(cfg.longitude));var isDL=Boolean(cfg.allowAnyLocation);inside=isDL||(dist<=Number(cfg.radiusMeters||100));var done=todayDone();var t=hol.isHoliday?"Presensi tidak diperlukan hari ini":(cfg.isOnLeave?"Sedang Cuti (Tidak Perlu Absen)":(isDL?("Dinas Luar • Bebas Lokasi ("+Math.round(dist)+"m)"):(Math.round(dist)+"m ("+(inside?"Dalam Radius":"Luar Radius - Dikunci")+")")));G("gpsTxt").textContent=t;G("gpsTxt").style.color=(hol.isHoliday||cfg.isOnLeave)?"#FDE68A":(inside?"#6EE7B7":"#FCA5A5");G("tDst").textContent=hol.isHoliday?"--":(Math.round(dist)+"m");G("mGps").textContent=isDL?("DINAS LUAR • Bebas Lokasi • Akurasi ±"+Math.round(gps.accuracy||0)+"m"):("GPS: "+t+" • Maks "+cfg.radiusMeters+"m • Akurasi ±"+Math.round(gps.accuracy||0)+"m");G("ctaBtn").disabled=hol.isHoliday||cfg.isOnLeave||done||!inside;G("mSend").disabled=hol.isHoliday||cfg.isOnLeave||done||!(inside&&photoB64);}',
    'function scanGps(){if(!navigator.geolocation){G("gpsTxt").textContent="GPS tidak didukung";return;}navigator.geolocation.getCurrentPosition(function(p){gps=p.coords;calcDist();},function(){G("gpsTxt").textContent="Izin GPS ditolak / gagal";G("ctaBtn").disabled=true;},{enableHighAccuracy:true,timeout:12000});}',
    'function openModal(){var hol=getHolToday();if(hol.isHoliday){msg("Selamat Berlibur! "+hol.holidayName+". Presensi tidak diperlukan.");return;}if(cfg.isOnLeave){msg("Anda sedang dalam status Cuti.");return;}if(todayDone()){msg("Presensi Masuk & Pulang hari ini sudah selesai (maks. 1 kali/hari).");return;}if(!gps){msg("Tunggu sinyal GPS aktif dulu.");scanGps();return;}if(!inside&&!cfg.allowAnyLocation){msg("Di luar lokasi tugas ("+Math.round(dist)+"m, maks "+cfg.radiusMeters+"m).");return;}photoB64="";G("mImg").style.display="none";G("mPh").style.display="block";G("mSend").disabled=true;G("mNote").value="";G("mTitle").textContent=(aType==="PULANG"?"Check-Out Pulang":"Check-In Masuk")+(cfg.allowAnyLocation?" (Dinas Luar)":"");G("selfieMod").classList.add("show");scanGps();}',
    'function closeModal(){G("selfieMod").classList.remove("show");}',
    'function onCamFile(e){var f=e.target.files&&e.target.files[0];if(!f)return;var rd=new FileReader();rd.onload=function(){var im=new Image();im.onload=function(){var s=Math.min(1,600/im.width),cv=document.createElement("canvas");cv.width=Math.round(im.width*s);cv.height=Math.round(im.height*s);cv.getContext("2d").drawImage(im,0,0,cv.width,cv.height);photoB64=cv.toDataURL("image/jpeg",0.72);G("mImg").src=photoB64;G("mImg").style.display="block";G("mPh").style.display="none";G("mSend").disabled=getHolToday().isHoliday||todayDone()||!(inside||cfg.allowAnyLocation);};im.src=rd.result;};rd.readAsDataURL(f);}',
    'function sendAbsen(){var hol=getHolToday();if(hol.isHoliday){msg("Selamat Berlibur! Presensi tidak diperlukan.");return;}if(!photoB64){msg("Ambil foto selfie dulu.");return;}if(cfg.isOnLeave){msg("Anda sedang dalam status Cuti.");return;}if(todayDone()){msg("Presensi hanya dapat dilakukan 1 kali per hari.");return;}if(!gps||(!inside&&!cfg.allowAnyLocation)){msg("Presensi hanya di lokasi tugas.");return;}var b=G("mSend");b.disabled=true;b.textContent="Mengirim...";var now=new Date(),dt=localDate(),tm=now.toTimeString().slice(0,8);google.script.run.withSuccessHandler(function(res){b.disabled=!(inside||cfg.allowAnyLocation);b.textContent="Kirim Presensi ke Sheets";if(res&&res.deviceMismatch){handleMismatch(res.message);return;}if(res&&res.ok){closeModal();msg(res.message||"Presensi terkirim ke Google Sheets!");loadHist();}else{msg((res&&res.message)||"Presensi ditolak server.");loadHist();}}).withFailureHandler(function(err){b.disabled=!(inside||cfg.allowAnyLocation);b.textContent="Kirim Presensi ke Sheets";msg("Error: "+err.message);}).webSubmitAttendance({apiKey:API_KEY,type:aType,date:dt,time:tm,nip:prof.nip,nama:prof.nama,jabatan:prof.jabatan,divisi:prof.divisi,latitude:gps.latitude,longitude:gps.longitude,distanceMeters:dist,insideRadius:inside||Boolean(cfg.allowAnyLocation),selfieBase64:photoB64,note:G("mNote").value.trim(),deviceId:DEV_ID,deviceInfo:DEV_INFO});}',
    'function msg(t){var e=G("toast");e.textContent=t;e.style.display="block";setTimeout(function(){e.style.display="none";},3800);}',
    'function esc(s){return String(s||"").replace(/&/g,"&amp;").replace(/</g,"&lt;").replace(/>/g,"&gt;").replace(/"/g,"&quot;");}',
    '</script></body></html>'
  ].join('');
}
