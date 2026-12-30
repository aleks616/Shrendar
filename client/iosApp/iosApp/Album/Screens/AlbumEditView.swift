//
//  AlbumEditView.swift
//  iosApp
//
//  Created by Aleks Jankowiak on 12/12/2026.
//

import SharedLogic
import SwiftUI

struct AlbumValues {
	var band: Band?
	var title: String = ""
	var releaseDate: Foundation.Date?
	var albumType: String?
	var importance: Int = 0
	var description: String = ""
	var genre: Int32?
	var artworkUrl: String = ""
}

struct AlbumEditView: View {
	let albumId: Int

	@State private var currentAlbum: Album?
	@State private var isLoading = true
	@State private var newAlbum = AlbumValues()
	@State private var resultText: String = ""

	var minReleaseDate: Foundation.Date {
		guard let year = newAlbum.band?.formedYear?.intValue else { return .distantPast }
		return Calendar.current.date(from: DateComponents(year: Int(year), month: 1, day: 1)) ?? .distantPast
	}

	func loadAlbum() {
		Task {
			do {
				currentAlbum = try await AlbumClient().getAlbum(id: Int64(albumId))
				newAlbum = AlbumValues(
					band: currentAlbum?.band,
					title: currentAlbum?.title ?? "",
					releaseDate: (currentAlbum?.releaseDate).flatMap {
						try? Foundation.Date(
							$0,
							strategy: Foundation.Date.ISO8601FormatStyle(timeZone: Calendar.current.timeZone).year().month().day()
						)
					},
					albumType: currentAlbum?.type?.lowercased(),
					importance: Int(currentAlbum?.importance?.intValue ?? 0),
					description: currentAlbum?.description_ ?? "",
					genre: currentAlbum?.genre?.id,
					artworkUrl: currentAlbum?.artworkUrl ?? ""
				)
			}
			catch {
				currentAlbum = nil
			}
			isLoading = false
		}
	}

	var body: some View {
		NavigationStack {
			if isLoading {
				ProgressView()
					.controlSize(.large)
					.frame(maxWidth: .infinity, maxHeight: .infinity)
			}
			else {
				VStack(spacing: 4) {
					Text("Edit album data")
						.font(.system(size: 28.0, weight: .bold))

					Form {
						VStack(alignment: .leading, spacing: 6) {
							Text("Album id")
							TextField("Album id", text: .constant(currentAlbum.map { String(describing: $0.id) } ?? ""))
								.disabled(true)
								.padding(12)
								.background(Color.secondary.opacity(0.15))
								.cornerRadius(10)
						}

						VStack(alignment: .leading, spacing: 6) {
							BandPicker(selectedBand: Binding(
								get: {
									newAlbum.band.map {
										BandAlbumAddDto(id: $0.id, name: $0.name, formedYear: $0.formedYear, disbandedYear: $0.disbandedYear, country: nil)
									}
								},
								set: { selectedBand in
									if let selectedBand, selectedBand.id == currentAlbum?.band?.id {
										newAlbum.band = currentAlbum?.band
									}
									else {
										newAlbum.band = selectedBand.map {
											Band(id: $0.id, name: $0.name, formedYear: $0.formedYear, disbandedYear: $0.disbandedYear, status: nil, country: nil, description: nil, imageUrl: nil, averageGenre: nil)
										}
									}
								}
							))
							if newAlbum.band?.id != currentAlbum?.band?.id {
								Button("Revert") { newAlbum.band = currentAlbum?.band }
									.buttonStyle(.borderless)
							}
						}

						VStack(alignment: .leading, spacing: 6) {
							Text(localize(key: "album_title"))
							TextField(localize(key: "album_title"), text: $newAlbum.title)
								.padding(12)
								.background(Color.secondary.opacity(0.15))
								.cornerRadius(10)
							if newAlbum.title != (currentAlbum?.title ?? "") {
								Button("Revert") { newAlbum.title = currentAlbum?.title ?? "" }
									.buttonStyle(.borderless)
							}
						}

						VStack(alignment: .leading, spacing: 6) {
							CalendarDateField(
								label: localize(key: "release_date"),
								minDate: minReleaseDate,
								maxDate: Calendar.current.date(byAdding: .year, value: 1, to: Foundation.Date()) ?? .distantFuture,
								isDisabled: newAlbum.band == nil,
								fieldError: newAlbum.band == nil ? localize(key: "choose_band_first") : nil,
								date: $newAlbum.releaseDate
							)
							if newAlbum.releaseDate?.formatted(
								Foundation.Date.ISO8601FormatStyle(timeZone: Calendar.current.timeZone).year().month().day()
							) != currentAlbum?.releaseDate {
								Button("Revert") {
									newAlbum.releaseDate = (currentAlbum?.releaseDate).flatMap {
										try? Foundation.Date(
											$0,
											strategy: Foundation.Date.ISO8601FormatStyle(timeZone: Calendar.current.timeZone).year().month().day()
										)
									}
								}
								.buttonStyle(.borderless)
							}
						}

						VStack(alignment: .leading, spacing: 6) {
							AlbumTypePicker(albumType: $newAlbum.albumType, importance: $newAlbum.importance)
							if newAlbum.albumType != currentAlbum?.type?.lowercased() {
								Button("Revert") { newAlbum.albumType = currentAlbum?.type?.lowercased() }
									.buttonStyle(.borderless)
							}
						}

						VStack(alignment: .leading, spacing: 6) {
							AlbumImportancePicker(albumType: newAlbum.albumType, importance: $newAlbum.importance)
							if newAlbum.importance != Int(currentAlbum?.importance?.intValue ?? 0) {
								Button("Revert") {
									newAlbum.importance = newAlbum.albumType == "ep"
										? min(Int(currentAlbum?.importance?.intValue ?? 0), 3)
										: Int(currentAlbum?.importance?.intValue ?? 0)
								}
								.buttonStyle(.borderless)
							}
						}

						VStack(alignment: .leading, spacing: 6) {
							GenrePicker(genreId: $newAlbum.genre)
							if newAlbum.genre != currentAlbum?.genre?.id {
								Button("Revert") { newAlbum.genre = currentAlbum?.genre?.id }
									.buttonStyle(.borderless)
							}
						}

						VStack(alignment: .leading, spacing: 6) {
							Text(localize(key: "description"))
							TextField(localize(key: "enter_album_description"), text: $newAlbum.description, axis: .vertical)
								.lineLimit(4...)
								.padding(12)
								.background(Color.secondary.opacity(0.15))
								.cornerRadius(10)
							if newAlbum.description != (currentAlbum?.description_ ?? "") {
								Button("Revert") { newAlbum.description = currentAlbum?.description_ ?? "" }
									.buttonStyle(.borderless)
							}
						}

						VStack(alignment: .leading, spacing: 6) {
							ImageField(
								placeholder: localize(key: "enter_image_url"),
								description: localize(key: "album_artwork_url_info"),
								imageUrl: $newAlbum.artworkUrl
							)
							if newAlbum.artworkUrl != (currentAlbum?.artworkUrl ?? "") {
								Button("Revert") { newAlbum.artworkUrl = currentAlbum?.artworkUrl ?? "" }
									.buttonStyle(.borderless)
							}
						}

						Section {
							VStack {
								Button(action: submit) {
									Text("Confirm changes").frame(width: 180)
								}
								.buttonStyle(.plain)
								.padding()
								.background(Color.accentColor)
								.foregroundColor(.white)
								.glassEffect()
								.cornerRadius(25)

                                if !resultText.isEmpty {
                                    Text(localize(key: resultText))
                                }
							}
							.frame(maxWidth: .infinity)
							.padding(.bottom, 8)
						}
						.listRowBackground(Color.clear)
					}
					.simultaneousGesture(TapGesture().onEnded {
						UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
					})
				}
			}
		}
		.onAppear {
			loadAlbum()
		}
	}

	func submit() {
		let token = KeychainService.retrieveToken() ?? ""

		Task {
			do {
				let editedAlbum = AlbumAddDto(
					id: KotlinLong(value: Int64(albumId)),
					bandId: (newAlbum.band ?? currentAlbum?.band).map { KotlinInt(int: $0.id) },
					title: newAlbum.title,
					releaseDate: newAlbum.releaseDate?.formatted(
						Foundation.Date.ISO8601FormatStyle(timeZone: Calendar.current.timeZone).year().month().day()
					) ?? currentAlbum?.releaseDate,
					type: (newAlbum.albumType ?? currentAlbum?.type)?.uppercased(),
					description: newAlbum.description,
					mainSubgenre: (newAlbum.genre ?? currentAlbum?.genre?.id).map { KotlinInt(int: $0) },
					importance: KotlinInt(int: Int32(newAlbum.importance)),
					artworkUrl: newAlbum.artworkUrl
				)
				resultText = try await AlbumClient().editAlbum(album: editedAlbum, token: token)
			}
			catch {

			}
		}
	}
}
