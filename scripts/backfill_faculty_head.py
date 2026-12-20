#!/usr/bin/env python3
"""
Backfill script: update <Head> metadata for faculty pages by fetching fresh
name/designation from Omniport and writing it into the XML files.

Usage:
  python3 backfill_faculty_head.py /path/to/xml/root

Reads `components.json` in the repository root to obtain the Omniport base URL
and `secret_token` for Authorization header.
"""
import sys
import json
import os
import requests
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(__file__))
COMPONENTS_JSON = os.path.join(ROOT, 'components.json')

if len(sys.argv) < 2:
    print('Usage: backfill_faculty_head.py /path/to/xml/root')
    sys.exit(2)

xml_root = sys.argv[1]

with open(COMPONENTS_JSON, 'r') as f:
    comp = json.load(f)

base_urls = comp.get('LibraryConfig', {}).get('base_urls', {})
omni_base = base_urls.get('omniport_base_url')
if not omni_base:
    print('omniport_base_url not found in components.json')
    sys.exit(1)

secret = comp.get('LibraryConfig', {}).get('secret_token', '')
headers = {'Authorization': secret}

print('Using Omniport base:', omni_base)

for dirpath, dirs, files in os.walk(xml_root):
    for fn in files:
        if not fn.lower().endswith('.xml'):
            continue
        path = os.path.join(dirpath, fn)
        try:
            tree = ET.parse(path)
            root = tree.getroot()
        except Exception as e:
            print(f'Failed to parse XML {path}: {e}')
            continue

        # find first FacultyProfile element
        fp = root.find('.//FacultyProfile')
        if fp is None:
            continue
        emp = fp.attrib.get('employee_id')
        if not emp:
            continue

        try:
            url = f"{omni_base.rstrip('/')}/faculty_profile/{emp}"
            r = requests.get(url, headers=headers, timeout=10)
            r.raise_for_status()
            j = r.json()
            fullName = j.get('fullName', '')
            designation = j.get('designation', '')
        except Exception as e:
            print(f'API error for {emp} ({path}): {e}')
            continue

        head = root.find('.//Head')
        if head is None:
            # create head
            head = ET.Element('Head')
            root.insert(0, head)

        # set title attribute
        if fullName:
            head.set('title', fullName)

        # remove existing metas we will override
        def remove_matching_meta():
            to_remove = []
            for m in list(head.findall('Meta')):
                name = m.attrib.get('name', '')
                prop = m.attrib.get('property', '')
                if name in ('title', 'description', 'twitter:title', 'twitter:description') or prop in ('og:title', 'og:description'):
                    to_remove.append(m)
            for m in to_remove:
                head.remove(m)

        remove_matching_meta()

        def add_meta(name=None, prop=None, content=''):
            attrib = {}
            if name:
                attrib['name'] = name
            if prop:
                attrib['property'] = prop
            if content:
                attrib['content'] = content
            m = ET.Element('Meta', attrib)
            head.append(m)

        # add our metas
        if fullName:
            add_meta(name='title', content=fullName)
            add_meta(prop='og:title', content=fullName)
            add_meta(name='twitter:title', content=fullName)
        if designation:
            add_meta(name='description', content=designation)
            add_meta(prop='og:description', content=designation)
            add_meta(name='twitter:description', content=designation)

        # write back
        try:
            tree.write(path, encoding='utf-8', xml_declaration=True)
            print(f'Updated {path} -> {fullName} | {designation}')
        except Exception as e:
            print(f'Failed to write {path}: {e}')

print('Done')
