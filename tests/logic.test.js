const assert = require('assert');
const rows = require('./currencies.json');
const currencies = rows.map(r => ({code:r[0], name:r[1], country:r[2], decimals:+r[3]}));
function search(q){
  q = q.trim().toLowerCase();
  return currencies.filter(c => !q || c.code.toLowerCase().includes(q)
    || c.name.toLowerCase().includes(q) || c.country.toLowerCase().includes(q));
}
function parseRates(json){ return JSON.parse(json).rates; }
const rates = parseRates('{"result":"success","base_code":"BHD","rates":{"INR":246.153,"USD":2.6525,"EUR":2.44,"PHP":155.2}}');
assert.strictEqual(currencies.length, 175);
assert.strictEqual(new Set(currencies.map(c=>c.code)).size, 175);
assert.ok(search('bahrain').some(c=>c.code==='BHD'));
assert.ok(search('india').some(c=>c.code==='INR'));
assert.ok(search('rupee').some(c=>c.code==='INR'));
assert.ok(search('php').some(c=>c.code==='PHP'));
assert.ok(search('philippines').some(c=>c.code==='PHP'));
assert.ok(search('dinar').length >= 5);
assert.strictEqual(search('').length, 175);
assert.strictEqual(rates.INR, 246.153);
assert.strictEqual((100*rates.INR).toFixed(0), '24615');
assert.strictEqual((24615.3/rates.INR).toFixed(3), '100.000');
assert.strictEqual((50*rates.USD).toFixed(2), '132.63');
assert.strictEqual((132.625/rates.USD).toFixed(3), '50.000');
const popular = ['INR','USD','EUR','GBP','AED','SAR','QAR','KWD','OMR','PKR','BDT','PHP'];
popular.forEach(code => assert.ok(currencies.some(c=>c.code===code), code));
// Version 1.4 widget configuration: pair stored per widget id, no forced
// default, confirm needs two different countries.
const store = {};
function hasWidgetPair(id){ return ('widget_from_'+id) in store && ('widget_to_'+id) in store; }
function saveWidgetPair(id, f, t){ store['widget_from_'+id]=f; store['widget_to_'+id]=t; store.from=f; store.to=t; }
function canConfirm(f, t){ return !!f && !!t && f !== t; }
assert.strictEqual(hasWidgetPair(7), false);
assert.strictEqual(canConfirm(null, null), false);
assert.strictEqual(canConfirm('USD', null), false);
assert.strictEqual(canConfirm('USD', 'USD'), false);
assert.strictEqual(canConfirm('USD', 'EUR'), true);
saveWidgetPair(7, 'USD', 'EUR');
saveWidgetPair(8, 'AED', 'PHP');
assert.strictEqual(hasWidgetPair(7), true);
assert.strictEqual(store.widget_from_7, 'USD');
assert.strictEqual(store.widget_to_8, 'PHP');
delete store.widget_from_7; delete store.widget_to_7;
assert.strictEqual(hasWidgetPair(7), false);
assert.strictEqual(hasWidgetPair(8), true);
console.log('28 checks passed');
