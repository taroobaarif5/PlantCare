// Capture / pick a plant photo and prepare it for the backend (max 1024 px JPEG, base64).
import { ImageManipulator, SaveFormat } from 'expo-image-manipulator';
import * as ImagePicker from 'expo-image-picker';

export interface PreparedImage { uri: string; base64: string; width: number; height: number }

export class PickError extends Error {}

async function prepare(asset: ImagePicker.ImagePickerAsset): Promise<PreparedImage> {
  const ctx = ImageManipulator.manipulate(asset.uri, { maxWidth: 2048, maxHeight: 2048 });
  const longest = Math.max(asset.width || 0, asset.height || 0);
  if (!longest || longest > 1024) {
    ctx.resize(asset.width >= asset.height ? { width: 1024, height: null } : { width: null, height: 1024 });
  }
  const ref = await ctx.renderAsync();
  const out = await ref.saveAsync({ format: SaveFormat.JPEG, compress: 0.85, base64: true });
  if (!out.base64) throw new PickError('Could not read the photo. Please try another image.');
  return { uri: out.uri, base64: out.base64, width: out.width, height: out.height };
}

export async function takePhoto(): Promise<PreparedImage | null> {
  const perm = await ImagePicker.requestCameraPermissionsAsync();
  if (!perm.granted) {
    throw new PickError(perm.canAskAgain
      ? 'Camera permission is needed to scan a plant.'
      : 'Camera access is blocked. Enable it for Expo Go / PlantCare in your phone Settings > Apps > Permissions.');
  }
  const res = await ImagePicker.launchCameraAsync({ mediaTypes: ['images'], quality: 0.9, allowsEditing: false });
  if (res.canceled || !res.assets?.length) return null;
  return prepare(res.assets[0]);
}

export async function pickFromGallery(): Promise<PreparedImage | null> {
  const perm = await ImagePicker.requestMediaLibraryPermissionsAsync();
  if (!perm.granted && perm.accessPrivileges !== 'limited') {
    throw new PickError('Photo library permission is needed to upload a plant image.');
  }
  const res = await ImagePicker.launchImageLibraryAsync({ mediaTypes: ['images'], quality: 0.9, allowsEditing: false });
  if (res.canceled || !res.assets?.length) return null;
  return prepare(res.assets[0]);
}
